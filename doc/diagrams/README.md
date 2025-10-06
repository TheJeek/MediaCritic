Author: Jonas Lanz

# C4 and Deployment Diagrams

Created and generated using PlantUML

* [PlantUML](https://www.plantuml.com)

    - Using https://github.com/plantuml-stdlib/C4-PlantUML

# Class Diagrams

ClassDiagram.jpg showing the Class Diagrams for each module, generated using Intellij.

To generate new ones right click Module/Folder > Diagrams > Show Diagram > Java Classes

- movie-data-service | Layout > Nets > Organic
- tmdb-integration-service | Layout > Tree > Compact
- movie-ui-service/src | Layout > Tree > Edge Bundled Balloons

# Database ER-Diagram

Generated using DBeaver > Schemas > Public > Tables > Diagram

# Javadoc HTML for DTOs/Entities Description/Usage

Location: Folders called "javadocs", open "index.html" and open in browser

Generated JavaDoc Comments and HTML page using JavaDoc Plugin

- movie-data-service | Generated with command: "mvn javadoc:javadoc" | Generates in target/reports/apidocs

- tmdb-integration-service | Generated with command: "mvn javadoc:javadoc" | Generates in target/reports/apidocs

# Swagger-UI static HTML

Generated using https://github.com/swagger-api/swagger-ui

- Get Template and copy "dist" folder, export /v3/api-docs, adjusted swagger-initializer.js => result static swagger-ui
  index.html (open in browser)

# Swagger-UI dynamic HTML

You can also use and test the api calls if you deploy the containers, using restart-services.bat (windows) or
deploy-local.sh (linux) and then access them via

- http://localhost:8080/swagger-ui/index.html#/
- http://localhost:8080/v3/api-docs
- http://localhost:8001/swagger-ui/index.html#/
- http://localhost:8001/v3/api-docs

# Generate folder structure (power-shell)

Run "tree /A /F > structure.txt" in each module