Author: Jonas Lanz

# Diagrams

All diagrams can be viewed in the diagrams folder

# Deploy Containers:

1. Start Docker Engine
2. Make sure java version 17+ is installed.
    1. You can check java version with "java --version"
    2. Otherwise, download newer JDK and adjust system environment paths (you might also have to remove the old path)
3. Make sure Maven is installed since the scripts require it.
    1. You can test maven commands by running "mvn clean package -DskipTests" in either movie-data-service or
       tmdb-integration-service module.
4. Run Script.
    1. (Windows local)
        1. run .\restart-services.bat
    2. (Linux local)
        1. chmod +x deploy-local.sh
        2. run ./deploy-local.sh
    3. (Linux-Cloud)
        1. Adjust VITE_API_URL & VITE_TMDB_URL in movie-ui-service/Dockerfile to match cloud ip.
        2. Copy and replace nginx default config in cloud => "/etc/nginx/sites-available/default" with contents of
           nginx-config-default
        3. You may have to adjust Security Groups on your cloud so it is accessible from outside.
        4. chmod +x deploy.sh
        5. run ./deploy.sh

### Regarding Spring-Profiles in movie-data-service

Ensures application-prod.properties is applied if deployed on cloud and application-dev.properties is applied for local
because the database changes from localhost to docker container name.

### Regarding Environment-Variables in movie-ui-service

By running the movie-ui-service frontend locally without the docker-container using the command "npm run dev" vite will
use the .env.development file to set the environment variables to localhost.

Otherwise, Dockerfile and Dockerfile.dev in movie-ui-service set the correct environment variables if you want to deploy
locally or on cloud via the scripts which use docker.

### Regarding Observability

The docker-compose.yaml file has several additional defined containers that can and will run if deployed locally, but
since for this project only very low level and basic testing with Grafana, Prometheus and Jaeger was done I left in the
container declarations, but they can be ignored because BwCloud did not provide enough resources for them to run
properly on the cloud and it was not a project requirement.

## Configuration Files

### Properties/Environment

- \MediaCritic\movie-data-service\src\main\resources\application.properties
- \MediaCritic\movie-data-service\src\main\resources\application-dev.properties
- \MediaCritic\movie-data-service\src\main\resources\application-prod.properties
- \MediaCritic\tmdb-integration-service\src\main\resources\application.properties
- \MediaCritic\movie-ui-service\.env
- \MediaCritic\movie-ui-service\.env.development
- \MediaCritic\movie-ui-service\.env.production

### Dependency Files

- (main) \MediaCritic\pom.xml
- (child) \MediaCritic\movie-data-service\pom.xml
- (child) \MediaCritic\tmdb-integration-service\pom.xml
- (child) \MediaCritic\movie-ui-service\pom.xml

- \MediaCritic\movie-ui-service\package.json
