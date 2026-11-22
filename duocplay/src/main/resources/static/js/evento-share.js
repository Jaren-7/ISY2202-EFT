document.addEventListener("DOMContentLoaded", function () {

    // Obtener la URL actual del evento
    function obtenerUrlEvento() {
        return window.location.href;
    }

    // Compartir por WhatsApp
    function compartirWhatsApp() {
        const url = obtenerUrlEvento();

        const mensaje = encodeURIComponent(
            "¡Mira este evento en DUOCPLAY! " + url
        );

        window.open(
            "https://wa.me/?text=" + mensaje,
            "_blank",
            "noopener,noreferrer"
        );
    }

    // Compartir por Facebook
    function compartirFacebook() {
        const url = encodeURIComponent(obtenerUrlEvento());

        window.open(
            "https://www.facebook.com/sharer/sharer.php?u=" + url,
            "_blank",
            "noopener,noreferrer"
        );
    }

    // Compartir por X
    function compartirX() {
        const url = encodeURIComponent(obtenerUrlEvento());

        const mensaje = encodeURIComponent(
            "¡Mira este evento en DUOCPLAY!"
        );

        window.open(
            "https://twitter.com/intent/tweet?text=" +
            mensaje + "&url=" + url,
            "_blank",
            "noopener,noreferrer"
        );
    }

    // Copiar enlace
    async function copiarEnlace() {
        const url = obtenerUrlEvento();

        try {
            await navigator.clipboard.writeText(url);
            alert("¡Enlace copiado correctamente!");
        } catch {
            const input = document.createElement("textarea");

            input.value = url;
            document.body.appendChild(input);

            input.select();
            document.execCommand("copy");

            document.body.removeChild(input);

            alert("¡Enlace copiado correctamente!");
        }
    }

    // Registrar eventos de los botones
    document.querySelectorAll("[data-share]").forEach(function (boton) {

        boton.addEventListener("click", function () {

            const accion = boton.dataset.share;

            switch (accion) {
                case "whatsapp":
                    compartirWhatsApp();
                    break;

                case "facebook":
                    compartirFacebook();
                    break;

                case "x":
                    compartirX();
                    break;

                case "copy":
                    copiarEnlace();
                    break;
            }

        });

    });

});
