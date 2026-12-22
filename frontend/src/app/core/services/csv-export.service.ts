import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class CsvExportService {
  exportar<T>(datos: T[], nombreArchivo: string, columnas: (keyof T)[]): void {
    const cabecera = columnas.join(',') + '\n';
    const filas = datos.map((fila) =>
      columnas.map((c) => {
        const v = fila[c];
        return v == null ? '' : String(v).replace(/,/g, ';');
      }).join(',')
    ).join('\n');
    const blob = new Blob([cabecera + filas], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.setAttribute('href', url);
    a.setAttribute('download', nombreArchivo);
    a.click();
    URL.revokeObjectURL(url);
  }
}
