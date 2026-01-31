package com.books.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.Book;
import com.books.service.BookService;
import com.books.service.RecoAnalyticsService;
import com.books.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/book")
@CrossOrigin
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RecoAnalyticsService recoAnalyticsService;

    private Long getUserIdFromToken(HttpServletRequest request) {
        if (request == null) return null;
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                return jwtUtil.getUserIdFromToken(token);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    @GetMapping("/list")
    public Result<PageResult<Book>> getBookList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "12") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String ageRange,
            @RequestParam(defaultValue = "created_at") String sortBy,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            HttpServletRequest request) {
        
        Page<Book> page = new Page<>(current, size);
        Long finalUserId = userId != null ? userId : getUserIdFromToken(request);
        Page<Book> bookPage = bookService.getBookPage(page, keyword, categoryId, ageRange, sortBy, status, finalUserId);
        
        PageResult<Book> pageResult = PageResult.of(
            bookPage.getTotal(), 
            bookPage.getRecords(), 
            bookPage.getCurrent(), 
            bookPage.getSize()
        );

        try {
            if (keyword != null && !keyword.trim().isEmpty()) {
                recoAnalyticsService.recordSearch(finalUserId, keyword);
            }
        } catch (Exception ignored) {
        }
        
        return Result.success(pageResult);
    }

    @GetMapping("/manage")
    public Result<PageResult<Book>> getManageBookList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "20") Long size,
            @RequestParam(required = false) String keyword) {
        
        Page<Book> page = new Page<>(current, size);
        Page<Book> bookPage = bookService.getBookPage(page, keyword, null, null, "created_at", null, null);
        
        PageResult<Book> pageResult = PageResult.of(
            bookPage.getTotal(), 
            bookPage.getRecords(), 
            bookPage.getCurrent(), 
            bookPage.getSize()
        );
        
        return Result.success(pageResult);
    }

    @GetMapping("/detail")
    public Result<Book> getBookDetail(@RequestParam Long id) {
        Book book = bookService.getBookDetail(id);
        if (book != null) {
            return Result.success(book);
        } else {
            return Result.error("图书不存在或已下架");
        }
    }

    @GetMapping("/search")
    public Result<PageResult<Book>> searchBooks(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "12") Long size,
            @RequestParam String keyword,
            HttpServletRequest request) {
        
        Page<Book> page = new Page<>(current, size);
        Page<Book> bookPage = bookService.searchBooks(page, keyword);
        
        PageResult<Book> pageResult = PageResult.of(
            bookPage.getTotal(), 
            bookPage.getRecords(), 
            bookPage.getCurrent(), 
            bookPage.getSize()
        );

        try {
            Long userId = getUserIdFromToken(request);
            recoAnalyticsService.recordSearch(userId, keyword);
        } catch (Exception ignored) {
        }

        return Result.success(pageResult);
    }

    @GetMapping("/hot")
    public Result<java.util.List<Book>> getHotBooks(@RequestParam(defaultValue = "10") Integer limit) {
        java.util.List<Book> books = bookService.getHotBooks(limit);
        return Result.success(books);
    }

    @GetMapping("/recommend")
    public Result<java.util.List<Book>> getRecommendBooks(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        java.util.List<Book> books = bookService.getRecommendBooks(userId, limit);
        return Result.success(books);
    }

    @PostMapping("/create")
    public Result<String> createBook(@RequestBody Book book) {
        // 处理ISBN字段，如果为空则生成一个唯一的值
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            book.setIsbn(generateUniqueIsbn());
        }
        
        book.setStatus(0); // 默认待审核状态
        boolean success = bookService.save(book);
        if (success) {
            return Result.success("图书创建成功，等待审核");
        } else {
            return Result.error("图书创建失败");
        }
    }
    
    /**
     * 生成唯一的ISBN
     */
    private String generateUniqueIsbn() {
        // 生成一个20字符以内的唯一ID
        long timestamp = System.currentTimeMillis();
        int random = (int)(Math.random() * 10000);
        return "TMP" + String.valueOf(timestamp).substring(6) + String.format("%04d", random);
    }

    @PutMapping("/update")
    public Result<String> updateBook(@RequestBody Book book) {
        boolean success = bookService.updateById(book);
        if (success) {
            return Result.success("图书更新成功");
        } else {
            return Result.error("图书更新失败");
        }
    }

    @PutMapping("/status")
    public Result<String> updateBookStatus(
            @RequestParam Long bookId,
            @RequestParam Integer status) {
        boolean success = bookService.updateBookStatus(bookId, status);
        if (success) {
            return Result.success("图书状态更新成功");
        } else {
            return Result.error("图书状态更新失败");
        }
    }

    @DeleteMapping("/delete")
    public Result<String> deleteBook(@RequestParam Long bookId) {
        boolean success = bookService.removeById(bookId);
        if (success) {
            return Result.success("图书删除成功");
        } else {
            return Result.error("图书删除失败");
        }
    }

    @GetMapping("/user-behavior")
    public Result<java.util.List<Book>> getBooksByUserBehavior(
            @RequestParam Long userId,
            @RequestParam String behaviorType) {
        java.util.List<Book> books = bookService.getBooksByUserBehavior(userId, behaviorType);
        return Result.success(books);
    }
}
