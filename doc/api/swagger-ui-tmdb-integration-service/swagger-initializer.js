window.onload = () => {
    //<editor-fold desc="Changeable Configuration Block">

    // the following lines will be replaced by docker/configurator, when it runs in a docker-container
    // biome-ignore lint/correctness/noUndeclaredVariables: <explanation>
    window.ui = SwaggerUIBundle({
        url: "./swagger.json",
        dom_id: '#swagger-ui',
        deepLinking: true,
        presets: [
            // biome-ignore lint/correctness/noUndeclaredVariables: <explanation>
            SwaggerUIBundle.presets.apis,
            // biome-ignore lint/correctness/noUndeclaredVariables: <explanation>
            SwaggerUIStandalonePreset
        ],
        plugins: [
            // biome-ignore lint/correctness/noUndeclaredVariables: <explanation>
            SwaggerUIBundle.plugins.DownloadUrl
        ],
        layout: "StandaloneLayout"
    });

    //</editor-fold>
};
