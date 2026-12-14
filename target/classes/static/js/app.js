function addPosRow() {
  const container = document.getElementById('pos-items');
  if (!container) return;
  const firstRow = container.querySelector('.pos-row');
  if (!firstRow) return;
  const clone = firstRow.cloneNode(true);
  clone.querySelector('input[type="number"]').value = 1;
  container.appendChild(clone);
}
