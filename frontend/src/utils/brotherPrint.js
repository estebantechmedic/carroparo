// Ruta local al template .lbx (debe existir en cada estación de trabajo)
// El template solo necesita un objeto QR Code llamado "QR_CODE"
export const LABEL_TEMPLATE_PATH = 'C:\\CrashCart\\crashcart_qr.lbx';

// Nombre exacto como aparece en Dispositivos e impresoras de Windows
export const PRINTER_NAME = 'Brother PT-P750W';

// Espera a que la extensión b-PAC inyecte la clase en document.body
function waitForExtension(timeout = 3000) {
    if (document.body.classList.contains('bpac-extension-installed')) {
        return Promise.resolve();
    }
    return new Promise((resolve, reject) => {
        const timer = setTimeout(() => {
            observer.disconnect();
            reject(new Error(
                'El b-PAC Client Component no fue detectado. ' +
                'Verifica que la extensión esté instalada y habilitada en este sitio.'
            ));
        }, timeout);
        const observer = new MutationObserver(() => {
            if (document.body.classList.contains('bpac-extension-installed')) {
                clearTimeout(timer);
                observer.disconnect();
                resolve();
            }
        });
        observer.observe(document.body, { attributes: true, attributeFilter: ['class'] });
    });
}

// Llama un método del SDK b-PAC vía su protocolo de eventos DOM
function bpac(method, params = {}) {
    return new Promise((resolve, reject) => {
        const handler = (e) => {
            document.removeEventListener(method, handler);
            if (e.detail.connect === false) {
                reject(new Error(`b-PAC desconectado en: ${method}`));
            } else {
                resolve(e.detail);
            }
        };
        document.addEventListener(method, handler);
        document.dispatchEvent(
            new CustomEvent('bpac_send', { detail: { method, ...params } })
        );
    });
}

export async function printLotQrLabel(lot, copies = 1) {
    await waitForExtension();

    try {
        const opened = await bpac('IDocument::Open', { filePath: LABEL_TEMPLATE_PATH });
        if (!opened.ret) {
            throw new Error(`No se pudo abrir el template: ${LABEL_TEMPLATE_PATH}`);
        }

        // fit: -1 → ajusta objetos al tamaño real de la cinta (18 mm)
        await bpac('IDocument::SetPrinter', { name: PRINTER_NAME, fit: -1 });

        // Elimina el margen configurable — solo queda el mínimo físico del hardware (~3 mm)
        await bpac('IDocument::SetMarginLeftRight', { left: 0, right: 0 });

        // Busca el QR por nombre; si no lo encuentra usa índice 0
        const idxDetail = await bpac('IDocument::GetBarcodeIndex', { name: 'QR_CODE' });
        const barcodeIndex = (idxDetail.ret !== false && idxDetail.index != null)
            ? idxDetail.index
            : 0;
        await bpac('IDocument::SetBarcodeData', { index: barcodeIndex, text: lot.internalBarcode });

        const HALF_CUT = 512;
        await bpac('IDocument::StartPrint', { docName: 'CrashCart-QR', option: HALF_CUT });
        await bpac('IDocument::PrintOut', { copyCount: copies, option: 0 });
        await bpac('IDocument::EndPrint', {});
    } finally {
        // Siempre cerrar el template, incluso si hubo error
        await bpac('IDocument::Close', {}).catch(() => {});
    }
}
