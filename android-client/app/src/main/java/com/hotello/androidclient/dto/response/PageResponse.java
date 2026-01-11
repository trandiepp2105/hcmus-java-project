package com.hotello.androidclient.dto.response;

import java.util.List;

/**
 * Paginated response wrapper matching backend PageResponse format
 * 
 * @param <T> Type of items in the page
 */
public class PageResponse<T> {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private T items;

    // Constructors
    public PageResponse() {
    }

    // Getters
    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public T getItems() {
        return items;
    }

    // Setters
    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public void setItems(T items) {
        this.items = items;
    }
}
