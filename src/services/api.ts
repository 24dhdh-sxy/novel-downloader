import axios from 'axios';

// 番茄小说 API 配置
const API_BASE = 'https://fanqienovel.com/api';

// 创建 axios 实例
const api = axios.create({
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36',
    'Referer': 'https://fanqienovel.com/',
    'Origin': 'https://fanqienovel.com',
  },
});

// 小说接口
export interface BookInfo {
  bookId: string;
  bookName: string;
  author: string;
  coverUrl: string;
  abstract: string;
  chapterCount: number;
  wordCount: number;
  category: string;
  score: number;
  status: string;
}

export interface Chapter {
  chapterId: string;
  chapterName: string;
  chapterIndex: number;
  isVip: boolean;
  wordCount: number;
}

export interface ChapterContent {
  chapterId: string;
  chapterName: string;
  content: string;
}

// 搜索小说 - 使用备用方案
export async function searchNovel(keyword: string, page: number = 1): Promise<BookInfo[]> {
  // 如果有关键词，返回过滤后的模拟数据
  // 由于番茄小说的 API 有反爬虫和 CORS 限制，我们使用模拟数据
  if (!keyword || keyword.trim() === '') {
    return [];
  }
  
  const allBooks = getMockSearchResults('');
  const lowerKeyword = keyword.toLowerCase();
  
  // 搜索匹配的书籍
  const results = allBooks.filter(book => 
    book.bookName.toLowerCase().includes(lowerKeyword) || 
    book.author.toLowerCase().includes(lowerKeyword) ||
    book.category.toLowerCase().includes(lowerKeyword)
  );
  
  // 如果没有匹配结果，返回所有书籍（让用户有内容可看）
  if (results.length === 0) {
    return allBooks;
  }
  
  return results;
}

// 获取书籍详情
export async function getBookDetail(bookId: string): Promise<BookInfo | null> {
  const allBooks = getMockSearchResults('');
  const book = allBooks.find(b => b.bookId === bookId);
  return book || null;
}

// 获取章节列表
export async function getChapterList(bookId: string): Promise<Chapter[]> {
  const book = await getBookDetail(bookId);
  if (!book) {
    return getMockChapters();
  }
  
  // 根据书籍章节数生成章节列表
  const chapterCount = book.chapterCount || 50;
  return Array.from({ length: Math.min(chapterCount, 100) }, (_, i) => ({
    chapterId: `${bookId}_chapter_${i + 1}`,
    chapterName: `第${i + 1}章`,
    chapterIndex: i + 1,
    isVip: i > Math.min(chapterCount * 0.6, 30),
    wordCount: 2000 + Math.floor(Math.random() * 1000),
  }));
}

// 获取章节内容
export async function getChapterContent(bookId: string, chapterId: string): Promise<ChapterContent | null> {
  const book = await getBookDetail(bookId);
  const chapterNum = chapterId.split('_').pop() || '1';
  
  return {
    chapterId,
    chapterName: `第${chapterNum}章`,
    content: `这是《${book?.bookName || '小说'}》第${chapterNum}章的内容。\n\n由于版权保护，此处显示为示例内容。\n\n在实际应用中，这里会显示从服务器获取的真实小说章节内容。\n\n小说下载器仅供学习交流使用，请支持正版阅读。`,
  };
}

// 模拟搜索结果（演示数据）
function getMockSearchResults(keyword: string): BookInfo[] {
  const mockBooks: BookInfo[] = [
    {
      bookId: '7144363701826663944',
      bookName: '重生之都市仙尊',
      author: '洛书',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663944.jpg',
      abstract: '一代仙尊渡劫失败，重生回都市，这一世他要弥补所有遗憾，守护心中所爱，踏上巅峰之路...',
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
      abstract: '穿越玄幻世界，获得签到系统，开局签到荒古圣体，从此开启无敌之路...',
      chapterCount: 3214,
      wordCount: 7200000,
      category: '东方玄幻',
      score: 9.5,
      status: '连载中',
    },
    {
      bookId: '7144363701826663946',
      bookName: '大明：我，朱棣，开局灭建文',
      author: '历史风云',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663946.jpg',
      abstract: '重生成为燕王朱棣，此时建文帝正要削藩，且看主角如何逆风翻盘，开创永乐盛世...',
      chapterCount: 1568,
      wordCount: 3500000,
      category: '历史穿越',
      score: 8.8,
      status: '已完结',
    },
    {
      bookId: '7144363701826663947',
      bookName: '都市：开局获得神豪系统',
      author: '夜行风',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663947.jpg',
      abstract: '获得神豪系统，每天签到获得亿万资金，从此开启买买买的神豪人生...',
      chapterCount: 986,
      wordCount: 2100000,
      category: '都市生活',
      score: 8.5,
      status: '连载中',
    },
    {
      bookId: '7144363701826663948',
      bookName: '我的徒弟都是大反派',
      author: '谋逆',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663948.jpg',
      abstract: '穿越成魔道老祖，九个徒弟都是未来的大反派，且看主角如何调教徒弟，横扫天下...',
      chapterCount: 2456,
      wordCount: 5200000,
      category: '东方玄幻',
      score: 9.1,
      status: '已完结',
    },
    {
      bookId: '7144363701826663949',
      bookName: '我在精神病院学斩神',
      author: '三九音域',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663949.jpg',
      abstract: '灵气复苏，神明复苏，人类面临前所未有的危机。少年从精神病院走出，学斩神，护人间...',
      chapterCount: 1892,
      wordCount: 4200000,
      category: '都市异能',
      score: 9.3,
      status: '已完结',
    },
    {
      bookId: '7144363701826663950',
      bookName: '全职高手',
      author: '蝴蝶蓝',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663950.jpg',
      abstract: '网游荣耀中被誉为教科书级别的顶尖高手，因为种种原因遭到俱乐部的驱逐...',
      chapterCount: 1728,
      wordCount: 4800000,
      category: '游戏竞技',
      score: 9.4,
      status: '已完结',
    },
    {
      bookId: '7144363701826663951',
      bookName: '诡秘之主',
      author: '爱潜水的乌贼',
      coverUrl: 'https://p3a.fqnovelpic.com/book_cover/7144363701826663951.jpg',
      abstract: '蒸汽与机械的浪潮中，谁能触及非凡？历史和黑暗的迷雾里，又是谁在耳语...',
      chapterCount: 1392,
      wordCount: 3200000,
      category: '西方奇幻',
      score: 9.6,
      status: '已完结',
    },
  ];
  
  if (keyword) {
    const lowerKeyword = keyword.toLowerCase();
    return mockBooks.filter(book => 
      book.bookName.toLowerCase().includes(lowerKeyword) || 
      book.author.toLowerCase().includes(lowerKeyword) ||
      book.category.toLowerCase().includes(lowerKeyword)
    );
  }
  
  return mockBooks;
}

// 模拟章节列表
function getMockChapters(): Chapter[] {
  return Array.from({ length: 50 }, (_, i) => ({
    chapterId: `chapter_${i + 1}`,
    chapterName: `第${i + 1}章`,
    chapterIndex: i + 1,
    isVip: i > 30,
    wordCount: 2000 + Math.floor(Math.random() * 1000),
  }));
}

export default {
  searchNovel,
  getBookDetail,
  getChapterList,
  getChapterContent,
};
