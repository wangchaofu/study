import './styles.css';

const uploadUrl = '/large-data/upload/file';
const queryUrl = '/large-data/query';
const exportUrl = '/large-data/export';
const exportPageUrl = '/large-data/export/page';
const pageSize = 10;

let currentPageNum = 1;
let currentPageData = null;

document.querySelector('#app').innerHTML = `
  <section class="shell">
    <header class="topbar">
      <div>
        <h1>Cloud Study</h1>
        <p>upload_large_data</p>
      </div>
      <div class="endpoint-list">
        <span class="endpoint">POST ${uploadUrl}</span>
        <span class="endpoint">GET ${queryUrl}</span>
        <span class="endpoint">GET ${exportUrl}</span>
        <span class="endpoint">GET ${exportPageUrl}</span>
      </div>
    </header>

    <section class="panel">
      <div class="section-title">
        <h2>上传 Excel</h2>
        <span id="uploadStatus">待上传</span>
      </div>

      <form id="uploadForm">
        <label class="file-drop" for="fileInput" id="fileDrop">
          <input id="fileInput" name="file" type="file" accept=".xls,.xlsx" />
          <span class="file-title" id="fileTitle">选择 Excel 文件</span>
          <span class="file-meta" id="fileMeta">.xls / .xlsx</span>
        </label>

        <div class="actions">
          <button type="submit" id="submitButton">上传</button>
          <button type="button" class="ghost" id="resetButton">清空</button>
        </div>
      </form>
    </section>

    <section class="panel">
      <div class="section-title">
        <h2>查询与导出</h2>
        <span id="queryStatus">未查询</span>
      </div>

      <form class="query-form" id="queryForm">
        <label class="field">
          <span>上传批次号</span>
          <input id="batchInput" type="text" placeholder="例如 BATCH-20260531-TEST-001" />
        </label>
        <div class="actions inline">
          <button type="submit" id="queryButton">查询</button>
          <button type="button" class="ghost" id="exportButton">导出</button>
          <button type="button" class="ghost" id="exportPageButton">分批导出</button>
        </div>
      </form>

      <div class="summary" id="summary" hidden></div>
      <div class="table-wrap" id="tableWrap" hidden></div>
      <div class="pagination" id="pagination" hidden>
        <button type="button" class="ghost" id="prevPageButton">上一页</button>
        <span id="pageInfo">第 1 / 1 页</span>
        <button type="button" class="ghost" id="nextPageButton">下一页</button>
      </div>
      <pre class="result" id="result" hidden></pre>
    </section>
  </section>
`;

const uploadForm = document.querySelector('#uploadForm');
const queryForm = document.querySelector('#queryForm');
const fileInput = document.querySelector('#fileInput');
const fileTitle = document.querySelector('#fileTitle');
const fileMeta = document.querySelector('#fileMeta');
const submitButton = document.querySelector('#submitButton');
const resetButton = document.querySelector('#resetButton');
const queryButton = document.querySelector('#queryButton');
const exportButton = document.querySelector('#exportButton');
const exportPageButton = document.querySelector('#exportPageButton');
const batchInput = document.querySelector('#batchInput');
const result = document.querySelector('#result');
const summary = document.querySelector('#summary');
const tableWrap = document.querySelector('#tableWrap');
const pagination = document.querySelector('#pagination');
const prevPageButton = document.querySelector('#prevPageButton');
const nextPageButton = document.querySelector('#nextPageButton');
const pageInfo = document.querySelector('#pageInfo');
const uploadStatus = document.querySelector('#uploadStatus');
const queryStatus = document.querySelector('#queryStatus');

fileInput.addEventListener('change', () => {
  const file = fileInput.files?.[0];
  if (!file) {
    setFileInfo('选择 Excel 文件', '.xls / .xlsx');
    return;
  }

  setFileInfo(file.name, formatFileSize(file.size));
});

resetButton.addEventListener('click', () => {
  uploadForm.reset();
  setFileInfo('选择 Excel 文件', '.xls / .xlsx');
  uploadStatus.textContent = '待上传';
  hideMessage();
});

uploadForm.addEventListener('submit', async (event) => {
  event.preventDefault();

  const file = fileInput.files?.[0];
  if (!file) {
    showMessage('请先选择文件。', true);
    return;
  }

  const formData = new FormData();
  formData.append('file', file);

  submitButton.disabled = true;
  submitButton.textContent = '上传中';
  uploadStatus.textContent = '上传中';
  showMessage('上传请求处理中...', false);

  try {
    const response = await fetch(uploadUrl, {
      method: 'POST',
      body: formData
    });
    const payload = await readJsonResponse(response);

    if (!response.ok) {
      showMessage(formatPayload(payload), true);
      uploadStatus.textContent = '上传失败';
      return;
    }

    uploadStatus.textContent = '上传完成';
    showMessage(formatPayload(payload), false);
  } catch (error) {
    uploadStatus.textContent = '上传失败';
    showMessage(error.message || '上传失败。', true);
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = '上传';
  }
});

queryForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  currentPageNum = 1;
  await queryData(currentPageNum);
});

exportButton.addEventListener('click', () => {
  const uploadBatchNo = getUploadBatchNo();
  if (!uploadBatchNo) {
    showMessage('请先输入上传批次号。', true);
    return;
  }

  window.location.href = `${exportUrl}?uploadBatchNo=${encodeURIComponent(uploadBatchNo)}`;
});

exportPageButton.addEventListener('click', () => {
  const uploadBatchNo = getUploadBatchNo();
  if (!uploadBatchNo) {
    showMessage('请先输入上传批次号。', true);
    return;
  }

  window.location.href = `${exportPageUrl}?uploadBatchNo=${encodeURIComponent(uploadBatchNo)}`;
});

prevPageButton.addEventListener('click', async () => {
  if (!currentPageData || currentPageData.pageNum <= 1) {
    return;
  }
  await queryData(currentPageData.pageNum - 1);
});

nextPageButton.addEventListener('click', async () => {
  if (!currentPageData || currentPageData.pageNum >= currentPageData.totalPages) {
    return;
  }
  await queryData(currentPageData.pageNum + 1);
});

async function queryData(pageNum = 1) {
  const uploadBatchNo = getUploadBatchNo();
  if (!uploadBatchNo) {
    showMessage('请先输入上传批次号。', true);
    return;
  }

  queryButton.disabled = true;
  queryButton.textContent = '查询中';
  queryStatus.textContent = '查询中';
  showMessage('查询请求处理中...', false);
  tableWrap.hidden = true;
  summary.hidden = true;
  pagination.hidden = true;

  try {
    const response = await fetch(
      `${queryUrl}?uploadBatchNo=${encodeURIComponent(uploadBatchNo)}&pageNum=${pageNum}&pageSize=${pageSize}`
    );
    const payload = await readJsonResponse(response);

    if (!response.ok) {
      queryStatus.textContent = '查询失败';
      showMessage(formatPayload(payload), true);
      return;
    }

    const pageData = payload?.data || {};
    const rows = Array.isArray(pageData.records) ? pageData.records : [];
    currentPageData = {
      pageNum: Number(pageData.pageNum || pageNum),
      pageSize: Number(pageData.pageSize || pageSize),
      total: Number(pageData.total || 0),
      totalPages: Number(pageData.totalPages || 0),
      records: rows
    };

    queryStatus.textContent = `查询完成：共 ${currentPageData.total} 条`;
    renderSummary(uploadBatchNo, currentPageData);
    renderTable(rows);
    renderPagination(currentPageData);
    showMessage(formatPayload({
      code: payload.code,
      message: payload.message,
      pageNum: currentPageData.pageNum,
      pageSize: currentPageData.pageSize,
      total: currentPageData.total,
      currentCount: rows.length
    }), false);
  } catch (error) {
    queryStatus.textContent = '查询失败';
    showMessage(error.message || '查询失败。', true);
  } finally {
    queryButton.disabled = false;
    queryButton.textContent = '查询';
  }
}

function renderSummary(uploadBatchNo, pageData) {
  summary.hidden = false;
  summary.innerHTML = `
    <span>批次号：<strong>${escapeHtml(uploadBatchNo)}</strong></span>
    <span>总数：<strong>${pageData.total}</strong> 条</span>
    <span>当前页：<strong>${pageData.pageNum}</strong> / ${pageData.totalPages || 0}</span>
    <span>每页：<strong>${pageData.pageSize}</strong> 条</span>
  `;
}

function renderTable(rows) {
  if (rows.length === 0) {
    tableWrap.hidden = false;
    tableWrap.innerHTML = '<div class="empty">没有查询到数据。</div>';
    return;
  }

  const columns = Object.keys(rows[0] || {});
  const headerHtml = columns.map((column) => `<th>${escapeHtml(column)}</th>`).join('');
  const bodyHtml = rows.map((row) => {
    const cells = columns.map((column) => `<td>${escapeHtml(formatCell(row[column]))}</td>`).join('');
    return `<tr>${cells}</tr>`;
  }).join('');

  tableWrap.hidden = false;
  tableWrap.innerHTML = `
    <table>
      <thead><tr>${headerHtml}</tr></thead>
      <tbody>${bodyHtml}</tbody>
    </table>
  `;
}

function renderPagination(pageData) {
  pagination.hidden = pageData.total === 0;
  pageInfo.textContent = `第 ${pageData.pageNum} / ${pageData.totalPages || 0} 页`;
  prevPageButton.disabled = pageData.pageNum <= 1;
  nextPageButton.disabled = pageData.totalPages === 0 || pageData.pageNum >= pageData.totalPages;
}

function getUploadBatchNo() {
  return batchInput.value.trim();
}

function setFileInfo(title, meta) {
  fileTitle.textContent = title;
  fileMeta.textContent = meta;
}

function showMessage(message, isError) {
  result.hidden = false;
  result.textContent = message;
  result.classList.toggle('error', isError);
}

function hideMessage() {
  result.hidden = true;
  result.textContent = '';
  result.classList.remove('error');
}

async function readJsonResponse(response) {
  const text = await response.text();
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

function formatPayload(payload) {
  if (typeof payload === 'string') {
    return payload;
  }
  return JSON.stringify(payload, null, 2);
}

function formatFileSize(size) {
  if (size < 1024) {
    return `${size} B`;
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`;
  }
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
}

function formatCell(value) {
  if (value === null || value === undefined) {
    return '';
  }
  return String(value);
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#039;');
}
