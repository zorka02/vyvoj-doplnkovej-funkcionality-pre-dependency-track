call cd dependency-track-master
call mvn clean package -P clean-exclude-wars -P enhance -P embedded-jetty -DskipTests || echo "Maven build failed"

call cd ..\frontend-master
call npm install || echo "npm install failed"
call npm run build || echo "npm build failed"

call cd ..
call docker-compose down || echo "docker-compose down failed"
call docker rmi vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-apiserver:latest || echo "Failed to remove API server image"
call docker rmi vyvoj-doplnkovej-funkcionality-pre-dependency-track-dtrack-frontend:latest || echo "Failed to remove frontend image"
call docker rmi postgres:14-alpine || echo "Failed to remove postgres image"
call docker-compose up -d || echo "docker-compose up failed"
