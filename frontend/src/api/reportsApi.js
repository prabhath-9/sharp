import api from './axios';

export const reportsApi = {
  daily: () => api.get('/reports/daily').then((r) => r.data.data),
  weekly: () => api.get('/reports/weekly').then((r) => r.data.data),
  monthly: () => api.get('/reports/monthly').then((r) => r.data.data),

  /** Downloads the export as a file, using the authenticated axios instance (auth header attached). */
  async download(period, format) {
    const response = await api.get('/reports/export', {
      params: { period, format },
      responseType: 'blob',
    });
    const disposition = response.headers['content-disposition'] || '';
    const match = disposition.match(/filename="?([^"]+)"?/);
    const filename = match ? match[1] : `report.${format.toLowerCase()}`;

    const url = window.URL.createObjectURL(response.data);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};
