import axios from 'axios';

// 番茄小说 API 配置
const API_BASE = 'https://fanqienovel.com/api';

// 创建 axios 实例
const api = axios.create({
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36',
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

// 搜索小说
export async function searchNovel(keyword: string, page: number = 1): Promise<BookInfo[]> {
  try {
    const response = await api.get(`${API_BASE}/search`, {
      params: {
        query: keyword,
        page: page,
      },
    });
    
    if (response.data?.data?.search_book_info?.list) {
      return response.data.data.search_book_info.list.map((item: any) => ({
        bookId: item.book_id,
        bookName: item.book_name,
        author: item.author,
        coverUrl: item.thumb_url || item.cover_url,
        abstract: item.abstract || '',
        chapterCount: item.chapter_count || 0,
        wordCount: item.word_count || 0,
        category: item.category || '',
        score: item.score || 0,
        status: item.creation_status === 2 ? '已完结' : '连载中',
      }));
    }
    return [];
  } catch (error) {
    console.error('搜索失败:', error);
    // 返回模拟数据用于演示
    return getMockSearchResults(keyword);
  }
}

// 获取书籍详情
export async function getBookDetail(bookId: string): Promise<BookInfo | null> {
  try {
    const response = await api.get(`${API_BASE}/reader/directory/detail`, {
      params: { bookId },
    });
    
    if (response.data?.data) {
      const data = response.data.data;
      return {
        bookId: data.book_id,
        bookName: data.book_name,
        author: data.author,
        coverUrl: data.thumb_url,
        abstract: data.abstract,
        chapterCount: data.chapter_count,
        wordCount: data.word_count,
        category: data.category,
        score: data.score || 0,
        status: data.creation_status === 2 ? '已完结' : '连载中',
      };
    }
    return null;
  } catch (error) {
    console.error('获取书籍详情失败:', error);
    return null;
  }
}

// 获取章节列表
export async function getChapterList(bookId: string): Promise<Chapter[]> {
  try {
    const response = await api.get(`${API_BASE}/reader/directory/detail`, {
      params: { bookId },
    });
    
    if (response.data?.data?.chapterListWithVolume) {
      const chapters: Chapter[] = [];
      response.data.data.chapterListWithVolume.forEach((volume: any) => {
        volume.chapterList.forEach((chapter: any, index: number) => {
          chapters.push({
            chapterId: chapter.chapterId,
            chapterName: chapter.title,
            chapterIndex: index + 1,
            isVip: chapter.isVip || false,
            wordCount: chapter.wordCount || 0,
          });
        });
      });
      return chapters;
    }
    return [];
  } catch (error) {
    console.error('获取章节列表失败:', error);
    return getMockChapters();
  }
}

// 获取章节内容
export async function getChapterContent(bookId: string, chapterId: string): Promise<ChapterContent | null> {
  try {
    const response = await api.get(`${API_BASE}/reader/content`, {
      params: {
        bookId,
        chapterId,
      },
    });
    
    if (response.data?.data) {
      return {
        chapterId,
        chapterName: response.data.data.title,
        content: response.data.data.content,
      };
    }
    return null;
  } catch (error) {
    console.error('获取章节内容失败:', error);
    return null;
  }
}

// 模拟搜索结果（用于演示）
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
  ];
  
  // 根据关键词过滤
  if (keyword) {
    return mockBooks.filter(book => 
      book.bookName.includes(keyword) || 
      book.author.includes(keyword) ||
      book.category.includes(keyword)
    );
  }
  
  return mockBooks;
}

// 模拟章节列表
function getMockChapters(): Chapter[] {
  return Array.from({ length: 50 }, (_, i) => ({
    chapterId: `chapter_${i + 1}`,
    chapterName: `第${i + 1}章 精彩内容`,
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
