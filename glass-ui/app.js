// ===== 番茄小说液态玻璃 UI =====
// 对接你的 API

// API 配置 - 根据你的实际情况修改
const API_CONFIG = {
    // 你的 Web UI 地址（如果二进制文件启动了本地服务）
    baseUrl: 'http://127.0.0.1:8080',
    
    // 或者你的远程 API 地址
    // baseUrl: 'https://your-api-domain.com',
    
    // 番茄小说官方 API（从二进制提取）
    fanqieBase: 'https://fanqienovel.com/api',
    signBase: 'https://p3-reading-sign.fqnovelpic.com',
};

// DOM 元素
const elements = {
    searchInput: document.getElementById('searchInput'),
    searchBtn: document.getElementById('searchBtn'),
    results: document.getElementById('results'),
    loading: document.getElementById('loading'),
    bookDetail: document.getElementById('bookDetail'),
    detailContent: document.getElementById('detailContent'),
    closeDetail: document.getElementById('closeDetail'),
    toast: document.getElementById('toast'),
    tags: document.querySelectorAll('.tag'),
};

// 初始化
function init() {
    bindEvents();
    showToast('🎉 液态玻璃 UI 已加载');
}

// 绑定事件
function bindEvents() {
    // 搜索按钮
    elements.searchBtn.addEventListener('click', handleSearch);
    
    // 回车搜索
    elements.searchInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleSearch();
    });
    
    // 快捷标签
    elements.tags.forEach(tag => {
        tag.addEventListener('click', () => {
            elements.searchInput.value = tag.dataset.keyword;
            handleSearch();
        });
    });
    
    // 关闭详情
    elements.closeDetail.addEventListener('click', closeDetail);
    elements.bookDetail.addEventListener('click', (e) => {
        if (e.target === elements.bookDetail) closeDetail();
    });
}

// 搜索处理
async function handleSearch() {
    const keyword = elements.searchInput.value.trim();
    if (!keyword) {
        showToast('请输入搜索关键词');
        return;
    }
    
    showLoading(true);
    
    try {
        // 调用你的 API
        const results = await searchNovel(keyword);
        renderResults(results);
    } catch (error) {
        console.error('搜索失败:', error);
        showToast('搜索失败，使用模拟数据');
        // 使用模拟数据
        renderResults(getMockResults(keyword));
    } finally {
        showLoading(false);
    }
}

// 搜索 API - 对接你的接口
async function searchNovel(keyword) {
    // 方式1: 调用你的二进制文件的 Web UI API
    // const response = await fetch(`${API_CONFIG.baseUrl}/api/search?q=${encodeURIComponent(keyword)}`);
    
    // 方式2: 直接调用番茄小说 API
    const response = await fetch(`${API_CONFIG.fanqieBase}/reader/directory/detail?bookId=${encodeURIComponent(keyword)}`, {
        headers: {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
            'Referer': 'https://fanqienovel.com/',
        }
    });
    
    if (!response.ok) throw new Error('API request failed');
    
    const data = await response.json();
    
    // 解析你的 API 返回格式
    if (data.data) {
        return [parseBookData(data.data)];
    }
    
    return [];
}

// 解析书籍数据
function parseBookData(data) {
    return {
        bookId: data.book_id || data.bookId,
        bookName: data.book_name || data.bookName,
        author: data.author || '未知作者',
        coverUrl: data.thumb_url || data.cover_url || '',
        abstract: data.abstract || '暂无简介',
        chapterCount: data.chapter_count || 0,
        wordCount: data.word_count || 0,
        category: data.category || '未分类',
        score: data.score || 0,
        status: data.creation_status === 2 ? '已完结' : '连载中',
    };
}

// 渲染搜索结果
function renderResults(books) {
    if (!books || books.length === 0) {
        elements.results.innerHTML = `
            <div class="glass-card" style="text-align: center; padding: 40px;">
                <p style="color: rgba(255,255,255,0.7);">未找到相关书籍</p>
            </div>
        `;
        return;
    }
    
    elements.results.innerHTML = books.map(book => `
        <div class="glass-card book-card" data-id="${book.bookId}">
            <img src="${book.coverUrl || 'https://via.placeholder.com/80x110/667eea/ffffff?text=No+Cover'}" 
                 alt="${book.bookName}" 
                 class="book-cover"
                 onerror="this.src='https://via.placeholder.com/80x110/667eea/ffffff?text=No+Cover'">
            <div class="book-info">
                <div>
                    <h3 class="book-title">${book.bookName}</h3>
                    <p class="book-author">${book.author}</p>
                </div>
                <div class="book-meta">
                    <span class="book-score">⭐ ${book.score || '9.0'}</span>
                    <span class="book-category">${book.category}</span>
                    <span class="book-status ${book.status === '已完结' ? 'status-complete' : 'status-ongoing'}">
                        ${book.status}
                    </span>
                </div>
            </div>
        </div>
    `).join('');
    
    // 绑定点击事件
    document.querySelectorAll('.book-card').forEach(card => {
        card.addEventListener('click', () => showBookDetail(card.dataset.id));
    });
}

// 显示书籍详情
async function showBookDetail(bookId) {
    showToast('加载详情中...');
    
    try {
        // 获取详情 - 调用你的 API
        const book = await getBookDetail(bookId);
        renderDetail(book);
        elements.bookDetail.classList.remove('hidden');
    } catch (error) {
        console.error('获取详情失败:', error);
        showToast('获取详情失败');
    }
}

// 获取书籍详情
async function getBookDetail(bookId) {
    // 调用你的 API
    const response = await fetch(`${API_CONFIG.fanqieBase}/reader/directory/detail?bookId=${bookId}`, {
        headers: {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
            'Referer': 'https://fanqienovel.com/',
        }
    });
    
    if (!response.ok) throw new Error('Failed to get book detail');
    
    const data = await response.json();
    return parseBookData(data.data);
}

// 渲染详情
function renderDetail(book) {
    elements.detailContent.innerHTML = `
        <div class="detail-header">
            <img src="${book.coverUrl || 'https://via.placeholder.com/120x160/667eea/ffffff?text=No+Cover'}" 
                 alt="${book.bookName}" 
                 class="detail-cover"
                 onerror="this.src='https://via.placeholder.com/120x160/667eea/ffffff?text=No+Cover'">
            <div class="detail-info">
                <h2>${book.bookName}</h2>
                <p>${book.author} · ${book.category}</p>
                <div class="detail-stats">
                    <div class="stat-item">
                        <span class="stat-value">${book.score || '9.0'}</span>
                        <span class="stat-label">评分</span>
                    </div>
                    <div class="stat-item">
                        <span class="stat-value">${formatNumber(book.chapterCount)}</span>
                        <span class="stat-label">章节</span>
                    </div>
                    <div class="stat-item">
                        <span class="stat-value">${formatNumber(book.wordCount)}</span>
                        <span class="stat-label">字数</span>
                    </div>
                </div>
            </div>
        </div>
        <div class="detail-abstract">
            ${book.abstract}
        </div>
        <div class="action-btns">
            <button class="glass-btn" onclick="startDownload('${book.bookId}')">
                📥 开始下载
            </button>
            <button class="glass-btn primary" onclick="readOnline('${book.bookId}')">
                📖 在线阅读
            </button>
        </div>
    `;
}

// 关闭详情
function closeDetail() {
    elements.bookDetail.classList.add('hidden');
}

// 开始下载
async function startDownload(bookId) {
    showToast('🚀 开始下载任务...');
    
    // 调用你的下载 API
    try {
        // await fetch(`${API_CONFIG.baseUrl}/api/download`, {
        //     method: 'POST',
        //     headers: { 'Content-Type': 'application/json' },
        //     body: JSON.stringify({ bookId })
        // });
        
        showToast('✅ 下载任务已创建');
    } catch (error) {
        showToast('❌ 下载失败: ' + error.message);
    }
}

// 在线阅读
function readOnline(bookId) {
    showToast('📖 正在打开阅读器...');
    // 跳转到阅读页面或打开阅读器
}

// 显示/隐藏加载
function showLoading(show) {
    elements.loading.classList.toggle('hidden', !show);
    elements.results.classList.toggle('hidden', show);
}

// Toast 提示
function showToast(message) {
    elements.toast.textContent = message;
    elements.toast.classList.remove('hidden');
    
    setTimeout(() => {
        elements.toast.classList.add('hidden');
    }, 2500);
}

// 格式化数字
function formatNumber(num) {
    if (!num) return '0';
    if (num >= 10000) return (num / 10000).toFixed(1) + '万';
    return num.toString();
}

// 模拟数据（API 失败时使用）
function getMockResults(keyword) {
    return [
        {
            bookId: '7144363701826663944',
            bookName: '重生之都市仙尊',
            author: '洛书',
            coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663944.jpg',
            abstract: '一代仙尊渡劫失败，重生回都市...',
            chapterCount: 2856,
            wordCount: 5800000,
            category: '都市重生',
            score: 9.2,
            status: '已完结',
        },
        {
            bookId: '7144363701826663945',
            bookName: '玄幻：开局签到荒古圣体',
            author: '老鬼',
            coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663945.jpg',
            abstract: '穿越玄幻世界，获得签到系统...',
            chapterCount: 3214,
            wordCount: 7200000,
            category: '东方玄幻',
            score: 9.5,
            status: '连载中',
        },
    ];
}

// 启动
init();
