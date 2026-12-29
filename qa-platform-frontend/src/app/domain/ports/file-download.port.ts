export interface FileDownloadPort {
  saveBlobToDisk(blob: Blob, fileName: string): void;
}
