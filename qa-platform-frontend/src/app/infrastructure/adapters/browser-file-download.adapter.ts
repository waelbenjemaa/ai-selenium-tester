import { FileDownloadPort } from '../../domain/ports/file-download.port';

export class BrowserFileDownloadAdapter implements FileDownloadPort {
  saveBlobToDisk(blob: Blob, fileName: string): void {
    const objectUrl = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = objectUrl;
    anchor.download = fileName;
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    URL.revokeObjectURL(objectUrl);
  }
}
