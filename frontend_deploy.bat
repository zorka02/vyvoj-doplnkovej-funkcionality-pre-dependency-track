call cd frontend-master
call npm run build || echo "npm build failed"

call cd ..
call docker-compose down || echo "docker-compose down failed"
call docker rmi vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-frontend:latest || echo "Failed to remove frontend image"
call docker-compose up -d || echo "docker-compose up failed"
