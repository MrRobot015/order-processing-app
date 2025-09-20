#!/bin/bash

# A simple script to stop and remove all containers defined in docker-compose.yml.
# This script should be located in the /scripts folder.
# Example usage:
# ./scripts/stop.sh

# Exit immediately if a command exits with a non-zero status.
set -e

echo "Stopping Docker containers..."
# This command goes up one level to find the docker-compose.yml file.
docker-compose down

echo "Containers have been stopped."
