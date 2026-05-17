import { useState } from 'react';
import type { BookInfo, Chapter } from '../services/api';
import { searchNovel, getChapterList } from '../services/api';
import { 
  Search, 
  Download, 
  BookOpen, 
  Star, 
  FileText,
  Loader2,
  CheckCircle,
  Bookmark
} from 'lucide-react';
import './NovelDownloader.css';

const NovelDownloader = () => {
  const [activeTab, setActiveTab] = useState<'search' | 'download' | 'library'>('search');
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchResults, setSearchResults] = useState<BookInfo[]>([]);
  const [isSearching, setIsSearching] = useState(false);
  const [selectedBook, setSelectedBook] = useState<BookInfo | null>(null);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [isLoadingChapters, setIsLoadingChapters] = useState(false);
  const [selectedChapters, setSelectedChapters] = useState<Set<string>>(new Set());
  const [downloadProgress, setDownloadProgress] = useState(0);
  const [isDownloading, setIsDownloading] = useState(false);
  const [downloadQueue, setDownloadQueue] = useState<string[]>([]);

  // 搜索处理
  const handleSearch = async () => {
    if (!searchKeyword.trim()) return;
    
    setIsSearching(true);
    try {
      const results = await searchNovel(searchKeyword);
      setSearchResults(results);
    } catch (error) {
      console.error('搜索出错:', error);
    } finally {
      setIsSearching(false);
    }
  };

  // 选择书籍
  const handleSelectBook = async (book: BookInfo) => {
    setSelectedBook(book);
    setActiveTab('download');
    setIsLoadingChapters(true);
    try {
      const chapterList = await getChapterList(book.bookId);
      setChapters(chapterList);
    } catch (error) {
      console.error('获取章节失败:', error);
    } finally {
      setIsLoadingChapters(false);
    }
  };

  // 选择章节
  const toggleChapter = (chapterId: string) => {
    const newSelected = new Set(selectedChapters);
    if (newSelected.has(chapterId)) {
      newSelected.delete(chapterId);
    } else {
      newSelected.add(chapterId);
    }
    setSelectedChapters(newSelected);
  };

  // 全选/取消全选
  const toggleSelectAll = () => {
    if (selectedChapters.size === chapters.length) {
      setSelectedChapters(new Set());
    } else {
      setSelectedChapters(new Set(chapters.map(c => c.chapterId)));
    }
  };

  // 开始下载
  const startDownload = async () => {
    if (selectedChapters.size === 0 || !selectedBook) return;
    
    setIsDownloading(true);
    setDownloadProgress(0);
    
    const chapterIds = Array.from(selectedChapters);
    const total = chapterIds.length;
    
    for (let i = 0; i < total; i++) {
      await new Promise(resolve => setTimeout(resolve, 100));
      setDownloadProgress(((i + 1) / total) * 100);
    }
    
    setIsDownloading(false);
    setDownloadQueue(chapterIds);
  };

  // 格式化数字
  const formatNumber = (num: number): string => {
    if (num >= 10000) {
      return (num / 10000).toFixed(1) + '万';
    }
    return num.toString();
  };

  return (
    <div className="app-container">
      {/* 背景装饰 */}
      <div className="bg-decoration">
        <div className="bg-circle bg-circle-1"></div>
        <div className="bg-circle bg-circle-2"></div>
        <div className="bg-circle bg-circle-3"></div>
      </div>

      {/* 主容器 */}
      <div className="main-wrapper">
        {/* 侧边栏 */}
        <div className="sidebar glass animate-fade-in">
          <div className="sidebar-header">
            <div className="logo">
              <BookOpen size={28} />
              <span>小说下载器</span>
            </div>
          </div>
          
          <nav className="sidebar-nav">
            <button 
              className={`nav-item ${activeTab === 'search' ? 'active' : ''}`}
              onClick={() => setActiveTab('search')}
            >
              <Search size={20} />
              <span>搜索小说</span>
            </button>
            <button 
              className={`nav-item ${activeTab === 'download' ? 'active' : ''}`}
              onClick={() => setActiveTab('download')}
            >
              <Download size={20} />
              <span>下载管理</span>
            </button>
            <button 
              className={`nav-item ${activeTab === 'library' ? 'active' : ''}`}
              onClick={() => setActiveTab('library')}
            >
              <Bookmark size={20} />
              <span>我的书架</span>
            </button>
          </nav>

          <div className="sidebar-footer">
            <div className="stats-card glass-card">
              <div className="stat-item">
                <span className="stat-value">{downloadQueue.length}</span>
                <span className="stat-label">已下载</span>
              </div>
              <div className="stat-item">
                <span className="stat-value">{selectedChapters.size}</span>
                <span className="stat-label">待下载</span>
              </div>
            </div>
          </div>
        </div>

        {/* 主内容区 */}
        <div className="content-area">
          {activeTab === 'search' && (
            <div key="search" className="search-view animate-fade-in">
              {/* 搜索栏 */}
              <div className="search-bar glass-card">
                <div className="search-input-wrapper">
                  <Search size={20} className="search-icon" />
                  <input
                    type="text"
                    className="glass-input search-input"
                    placeholder="输入小说名称、作者或关键词搜索..."
                    value={searchKeyword}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                    onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
                  />
                </div>
                <button 
                  className="glass-button search-btn"
                  onClick={handleSearch}
                  disabled={isSearching}
                >
                  {isSearching ? (
                    <Loader2 size={18} className="animate-spin" />
                  ) : (
                    <Search size={18} />
                  )}
                  <span>搜索</span>
                </button>
              </div>

              {/* 搜索结果 */}
              <div className="search-results">
                {searchResults.length > 0 ? (
                  <div className="results-grid">
                    {searchResults.map((book, index) => (
                      <div
                        key={book.bookId}
                        className="book-card glass-card animate-fade-in"
                        style={{ animationDelay: `${index * 0.05}s` }}
                        onClick={() => handleSelectBook(book)}
                      >
                        <div className="book-cover">
                          <img 
                            src={book.coverUrl} 
                            alt={book.bookName}
                            onError={(e) => {
                              (e.target as HTMLImageElement).src = 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 140"><rect fill="%23667eea" width="100" height="140"/><text x="50" y="70" text-anchor="middle" fill="white" font-size="12">📚</text></svg>';
                            }}
                          />
                          <div className="book-status">{book.status}</div>
                        </div>
                        <div className="book-info">
                          <h3 className="book-title">{book.bookName}</h3>
                          <p className="book-author">{book.author}</p>
                          <div className="book-meta">
                            <span className="tag">{book.category}</span>
                            <span className="score">
                              <Star size={12} fill="#fbbf24" stroke="#fbbf24" />
                              {book.score}
                            </span>
                          </div>
                          <div className="book-stats">
                            <span>{formatNumber(book.wordCount)}字</span>
                            <span>{book.chapterCount}章</span>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="empty-state glass-card">
                    <BookOpen size={48} />
                    <p>输入关键词搜索小说</p>
                    <span>支持搜索小说名、作者名</span>
                  </div>
                )}
              </div>
            </div>
          )}

          {activeTab === 'download' && selectedBook && (
            <div key="download" className="download-view animate-fade-in">
              {/* 书籍信息 */}
              <div className="book-detail glass-card">
                <div className="detail-header">
                  <img 
                    src={selectedBook.coverUrl} 
                    alt={selectedBook.bookName}
                    className="detail-cover"
                  />
                  <div className="detail-info">
                    <h2>{selectedBook.bookName}</h2>
                    <p className="detail-author">作者：{selectedBook.author}</p>
                    <p className="detail-abstract">{selectedBook.abstract}</p>
                    <div className="detail-meta">
                      <span className="tag">{selectedBook.category}</span>
                      <span className="tag">{selectedBook.status}</span>
                      <span className="score">
                        <Star size={14} fill="#fbbf24" stroke="#fbbf24" />
                        {selectedBook.score}
                      </span>
                    </div>
                  </div>
                </div>
              </div>

              {/* 章节列表 */}
              <div className="chapter-section glass-card">
                <div className="chapter-header">
                  <h3>
                    <FileText size={20} />
                    章节列表
                    <span className="chapter-count">({chapters.length}章)</span>
                  </h3>
                  <div className="chapter-actions">
                    <button 
                      className="glass-button-secondary glass-button"
                      onClick={toggleSelectAll}
                    >
                      {selectedChapters.size === chapters.length ? '取消全选' : '全选'}
                    </button>
                    <button 
                      className="glass-button"
                      onClick={startDownload}
                      disabled={selectedChapters.size === 0 || isDownloading}
                    >
                      {isDownloading ? (
                        <Loader2 size={18} className="animate-spin" />
                      ) : (
                        <Download size={18} />
                      )}
                      <span>下载选中 ({selectedChapters.size})</span>
                    </button>
                  </div>
                </div>

                {/* 下载进度 */}
                {isDownloading && (
                  <div className="download-progress">
                    <div className="progress-bar">
                      <div 
                        className="progress-bar-fill"
                        style={{ width: `${downloadProgress}%` }}
                      />
                    </div>
                    <span className="progress-text">
                      下载中... {Math.round(downloadProgress)}%
                    </span>
                  </div>
                )}

                {/* 章节列表 */}
                <div className="chapter-list">
                  {isLoadingChapters ? (
                    <div className="loading-state">
                      <Loader2 size={32} className="animate-spin" />
                      <p>加载章节中...</p>
                    </div>
                  ) : (
                    chapters.map((chapter) => (
                      <div
                        key={chapter.chapterId}
                        className={`chapter-item ${selectedChapters.has(chapter.chapterId) ? 'selected' : ''}`}
                        onClick={() => toggleChapter(chapter.chapterId)}
                      >
                        <div className="chapter-checkbox">
                          {selectedChapters.has(chapter.chapterId) && (
                            <CheckCircle size={16} />
                          )}
                        </div>
                        <span className="chapter-name">{chapter.chapterName}</span>
                        <span className="chapter-words">{chapter.wordCount}字</span>
                        {chapter.isVip && <span className="vip-tag">VIP</span>}
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>
          )}

          {activeTab === 'download' && !selectedBook && (
            <div className="empty-state glass-card animate-fade-in">
              <Download size={48} />
              <p>请先搜索并选择小说</p>
              <span>点击搜索结果中的小说开始下载</span>
            </div>
          )}

          {activeTab === 'library' && (
            <div key="library" className="library-view animate-fade-in">
              <div className="empty-state glass-card">
                <Bookmark size={48} />
                <p>我的书架</p>
                <span>下载的小说将保存在这里</span>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default NovelDownloader;
