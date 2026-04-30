@echo off
echo Stopping all Maranata Store services...
cd docker
docker-compose down
echo Services stopped successfully!
pause