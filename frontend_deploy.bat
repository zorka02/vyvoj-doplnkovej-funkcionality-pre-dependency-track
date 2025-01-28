call cd frontend-master
call npm run build || echo "npm build failed"

call cd ..
call docker-compose down || echo "docker-compose down failed"

:: Removing old images
call docker rmi vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-frontend:latest || echo "Failed to remove frontend image"
call docker-compose up -d || echo "docker-compose up failed"

:: Tagging images
call docker tag vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-frontend:latest jurajmolcan/dependencytrack-frontend:latest || echo "Failed to tag API server image"

:: Pushing images to Docker Hub
call docker push jurajmolcan/dependencytrack-frontend:latest || echo "Failed to push frontend image"