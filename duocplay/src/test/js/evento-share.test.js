/**
 * Pruebas unitarias de evento-share.js (botones para compartir un evento)
 */

const RUTA_SCRIPT = "../../main/resources/static/js/evento-share.js";

function cargarPagina() {
    document.body.innerHTML = `
        <div class="share-buttons">
            <button type="button" data-share="whatsapp">WhatsApp</button>
            <button type="button" data-share="facebook">Facebook</button>
            <button type="button" data-share="x">X</button>
            <button type="button" data-share="copy">Copiar enlace</button>
            <button type="button" data-share="otro">Otro</button>
        </div>`;

    jest.isolateModules(() => {
        require(RUTA_SCRIPT);
    });

    document.dispatchEvent(new Event("DOMContentLoaded"));
}

function clic(accion) {
    document.querySelector(`[data-share="${accion}"]`).click();
}

// Espera a que terminen las promesas pendientes (copiar es async)
const esperar = () => new Promise((resolve) => setTimeout(resolve, 0));

describe("Compartir evento", () => {

    beforeEach(() => {
        window.open = jest.fn();
        window.alert = jest.fn();
        cargarPagina();
    });

    afterEach(() => {
        jest.restoreAllMocks();
    });

    test("WhatsApp abre wa.me con el enlace del evento codificado", () => {
        clic("whatsapp");

        const [url, destino, opciones] = window.open.mock.calls[0];

        expect(url.startsWith("https://wa.me/?text=")).toBe(true);
        expect(url).toContain(encodeURIComponent(window.location.href));
        expect(destino).toBe("_blank");
        // Evita que la pagina externa tenga acceso a DUOCPLAY
        expect(opciones).toBe("noopener,noreferrer");
    });

    test("Facebook abre el sharer con la URL del evento", () => {
        clic("facebook");

        expect(window.open).toHaveBeenCalledWith(
            "https://www.facebook.com/sharer/sharer.php?u=" + encodeURIComponent(window.location.href),
            "_blank",
            "noopener,noreferrer"
        );
    });

    test("X abre el intent con mensaje y URL", () => {
        clic("x");

        const url = window.open.mock.calls[0][0];

        expect(url).toContain("https://twitter.com/intent/tweet?text=");
        expect(url).toContain("&url=" + encodeURIComponent(window.location.href));
    });

    test("Copiar enlace usa el portapapeles del navegador", async () => {
        const writeText = jest.fn().mockResolvedValue();
        Object.defineProperty(navigator, "clipboard", { value: { writeText }, configurable: true });

        clic("copy");
        await esperar();

        expect(writeText).toHaveBeenCalledWith(window.location.href);
        expect(window.alert).toHaveBeenCalledWith("¡Enlace copiado correctamente!");
    });

    test("Si el portapapeles falla usa el metodo alternativo", async () => {
        const writeText = jest.fn().mockRejectedValue(new Error("sin permiso"));
        Object.defineProperty(navigator, "clipboard", { value: { writeText }, configurable: true });
        document.execCommand = jest.fn();

        clic("copy");
        await esperar();

        expect(document.execCommand).toHaveBeenCalledWith("copy");
        // El textarea temporal se elimina
        expect(document.querySelector("textarea")).toBeNull();
        expect(window.alert).toHaveBeenCalled();
    });

    test("Una accion desconocida no abre ninguna ventana", () => {
        clic("otro");

        expect(window.open).not.toHaveBeenCalled();
        expect(window.alert).not.toHaveBeenCalled();
    });
});
