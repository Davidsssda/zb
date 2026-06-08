//axios下载文件处理
export const downloadFileHandler = (res, filename) => {
  const blob = new Blob([res], {type: 'application/octet-stream'})
  const url = window.URL.createObjectURL(blob);
  const aLink = document.createElement("a");
  aLink.style.display = "none";
  aLink.href = url;
  aLink.setAttribute("download", decodeURI(filename));
  document.body.appendChild(aLink);
  aLink.click();
  document.body.removeChild(aLink);
  window.URL.revokeObjectURL(url);
}
