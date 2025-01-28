call cd dependency-track-master
call mvn clean package -P clean-exclude-wars -P enhance -P embedded-jetty -DskipTests || echo "Maven build failed"

call cd ..
call docker-compose down || echo "docker-compose down failed"

:: Removing old images
call docker rmi vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-apiserver:latest || echo "Failed to remove API server image"
call docker-compose up -d || echo "docker-compose up failed"

:: Tagging images
call docker tag vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-apiserver:latest jurajmolcan/dependencytrack-apiserver:latest || echo "Failed to tag API server image"

:: Pushing images to Docker Hub
call docker push jurajmolcan/dependencytrack-apiserver:latest || echo "Failed to push API server image"
