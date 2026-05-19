package com.novel.downloader.api;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.novel.downloader.model.Book;
import com.novel.downloader.model.Chapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * API客户端类
 * 用于与后端服务通信（二进制文件的Web接口）
 */
public class ApiClient {

    private static final String TAG = "ApiClient";
    private static final String BASE_URL = "http://127.0.0.1:8080";
    private static final int CONNECT_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 30000;

    private static ApiClient instance;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    private ApiClient() {
        executorService = Executors.newCachedThreadPool();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    /**
     * 搜索书籍
     */
    public void searchBooks(String keyword, int page, int pageSize, ApiCallback<List<Book>> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/search";
                JSONObject params = new JSONObject();
                params.put("keyword", keyword);
                params.put("page", page);
                params.put("pageSize", pageSize);

                String response = postRequest(url, params.toString());
                List<Book> books = parseBookList(response);
                postSuccess(callback, books);
            } catch (Exception e) {
                Log.e(TAG, "Search books failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取书籍详情
     */
    public void getBookDetail(String bookId, ApiCallback<Book> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/book/detail?bookId=" + bookId;
                String response = getRequest(url);
                Book book = parseBook(response);
                postSuccess(callback, book);
            } catch (Exception e) {
                Log.e(TAG, "Get book detail failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取章节列表
     */
    public void getChapters(String bookId, ApiCallback<List<Chapter>> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/book/chapters?bookId=" + bookId;
                String response = getRequest(url);
                List<Chapter> chapters = parseChapterList(response);
                postSuccess(callback, chapters);
            } catch (Exception e) {
                Log.e(TAG, "Get chapters failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取单个章节内容
     */
    public void getChapterContent(String bookId, String chapterId, ApiCallback<Chapter> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/chapter/content?bookId=" + bookId + "&chapterId=" + chapterId;
                String response = getRequest(url);
                Chapter chapter = parseChapter(response);
                postSuccess(callback, chapter);
            } catch (Exception e) {
                Log.e(TAG, "Get chapter content failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 下载整本书
     */
    public void downloadBook(String bookId, String format, ApiCallback<String> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/book/download";
                JSONObject params = new JSONObject();
                params.put("bookId", bookId);
                params.put("format", format);

                String response = postRequest(url, params.toString());
                JSONObject jsonObject = new JSONObject(response);
                String downloadUrl = jsonObject.optString("downloadUrl");
                postSuccess(callback, downloadUrl);
            } catch (Exception e) {
                Log.e(TAG, "Download book failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取热门书籍
     */
    public void getHotBooks(int limit, ApiCallback<List<Book>> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/books/hot?limit=" + limit;
                String response = getRequest(url);
                List<Book> books = parseBookList(response);
                postSuccess(callback, books);
            } catch (Exception e) {
                Log.e(TAG, "Get hot books failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取推荐书籍
     */
    public void getRecommendBooks(String category, int limit, ApiCallback<List<Book>> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/books/recommend?category=" + category + "&limit=" + limit;
                String response = getRequest(url);
                List<Book> books = parseBookList(response);
                postSuccess(callback, books);
            } catch (Exception e) {
                Log.e(TAG, "Get recommend books failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * 获取分类列表
     */
    public void getCategories(ApiCallback<List<String>> callback) {
        executorService.execute(() -> {
            try {
                String url = BASE_URL + "/api/categories";
                String response = getRequest(url);
                List<String> categories = parseStringList(response);
                postSuccess(callback, categories);
            } catch (Exception e) {
                Log.e(TAG, "Get categories failed", e);
                postError(callback, e.getMessage());
            }
        });
    }

    /**
     * GET请求
     */
    private String getRequest(String urlString) throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                return readStream(connection.getInputStream());
            } else {
                throw new IOException("HTTP error code: " + responseCode);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * POST请求
     */
    private String postRequest(String urlString, String jsonParams) throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setDoOutput(true);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonParams.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                return readStream(connection.getInputStream());
            } else {
                throw new IOException("HTTP error code: " + responseCode);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 读取输入流
     */
    private String readStream(InputStream inputStream) throws IOException {
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }
        return result.toString();
    }

    /**
     * 解析书籍列表
     */
    private List<Book> parseBookList(String json) throws JSONException {
        List<Book> books = new ArrayList<>();
        JSONObject response = new JSONObject(json);
        JSONArray data = response.optJSONArray("data");
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                books.add(parseBookObject(data.getJSONObject(i)));
            }
        }
        return books;
    }

    /**
     * 解析单个书籍
     */
    private Book parseBook(String json) throws JSONException {
        JSONObject response = new JSONObject(json);
        JSONObject data = response.optJSONObject("data");
        if (data != null) {
            return parseBookObject(data);
        }
        return null;
    }

    /**
     * 解析书籍对象
     */
    private Book parseBookObject(JSONObject obj) {
        Book book = new Book();
        book.setBookId(obj.optString("bookId"));
        book.setBookName(obj.optString("bookName"));
        book.setAuthor(obj.optString("author"));
        book.setCoverUrl(obj.optString("coverUrl"));
        book.setBookAbstract(obj.optString("abstract"));
        book.setChapterCount(obj.optInt("chapterCount"));
        book.setWordCount(obj.optLong("wordCount"));
        book.setCategory(obj.optString("category"));
        book.setScore(obj.optDouble("score", 0.0));
        book.setStatus(obj.optString("status"));
        return book;
    }

    /**
     * 解析章节列表
     */
    private List<Chapter> parseChapterList(String json) throws JSONException {
        List<Chapter> chapters = new ArrayList<>();
        JSONObject response = new JSONObject(json);
        JSONArray data = response.optJSONArray("data");
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                chapters.add(parseChapterObject(data.getJSONObject(i)));
            }
        }
        return chapters;
    }

    /**
     * 解析单个章节
     */
    private Chapter parseChapter(String json) throws JSONException {
        JSONObject response = new JSONObject(json);
        JSONObject data = response.optJSONObject("data");
        if (data != null) {
            return parseChapterObject(data);
        }
        return null;
    }

    /**
     * 解析章节对象
     */
    private Chapter parseChapterObject(JSONObject obj) {
        Chapter chapter = new Chapter();
        chapter.setChapterId(obj.optString("chapterId"));
        chapter.setChapterName(obj.optString("chapterName"));
        chapter.setChapterIndex(obj.optInt("chapterIndex"));
        chapter.setVip(obj.optBoolean("isVip", false));
        chapter.setWordCount(obj.optInt("wordCount"));
        chapter.setContent(obj.optString("content"));
        chapter.setBookId(obj.optString("bookId"));
        chapter.setCreateTime(obj.optLong("createTime"));
        chapter.setUpdateTime(obj.optLong("updateTime"));
        return chapter;
    }

    /**
     * 解析字符串列表
     */
    private List<String> parseStringList(String json) throws JSONException {
        List<String> list = new ArrayList<>();
        JSONObject response = new JSONObject(json);
        JSONArray data = response.optJSONArray("data");
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                list.add(data.getString(i));
            }
        }
        return list;
    }

    /**
     * 在主线程回调成功
     */
    private <T> void postSuccess(ApiCallback<T> callback, T result) {
        mainHandler.post(() -> callback.onSuccess(result));
    }

    /**
     * 在主线程回调错误
     */
    private <T> void postError(ApiCallback<T> callback, String error) {
        mainHandler.post(() -> callback.onError(error));
    }

    /**
     * API回调接口
     */
    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    /**
     * 关闭客户端
     */
    public void shutdown() {
        executorService.shutdown();
    }
}
