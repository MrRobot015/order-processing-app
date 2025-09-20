#!/bin/bash

# A simple script to build and run the application using Docker Compose.
# Use the -t flag to run tests before stopping.
# This script should be located in the /scripts folder.
# Example usage:
# ./scripts/start.sh              # Build and start the app
# ./scripts/start.sh -t           # Run tests then stop the containers

# Exit immediately if a command exits with a non-zero status.
set -e

# A flag to check if tests should be run
run_tests=0

# Parse command-line flags
while getopts "t" opt; do
  case $opt in
    t)
      run_tests=1
      ;;
    \?)
      echo "Invalid option: -$OPTARG" >&2
      exit 1
      ;;
  esac
done

# Shift off the options so that we can handle other arguments later if needed.
shift $((OPTIND-1))

if [ $run_tests -eq 1 ]; then
  echo "Starting Docker containers for testing..."
  docker-compose up -d

  echo "Running Spring Boot tests..."
  ././mvnw test -Dspring.profiles.active=test

  echo "Tests finished. Stopping containers..."
  docker-compose down

  echo "Test run complete."
else
  echo "Building the Spring Boot application..."
  ././mvnw clean package

  echo "Starting Docker containers..."
  # Use --build to ensure the Dockerfile is rebuilt if there are changes
  docker-compose up -d --build

  echo "Application is now running! Check it on http://localhost:8080"
fi
