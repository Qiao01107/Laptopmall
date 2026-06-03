
package com.laptopmall.page;

import java.util.List;

public class PageInfo<T> {
    private List<T> list;
    private Integer currentPage;
    private Integer pageSize;
    private Integer totalCount;

    public PageInfo() {
    }

    public PageInfo(List<T> list, Integer currentPage, Integer pageSize, Integer totalCount) {
        this.list = list;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalCount = totalCount;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getTotalPage() {
        if (totalCount == null || pageSize == null || pageSize == 0) {
            return 0;
        }
        return (totalCount + pageSize - 1) / pageSize;
    }

    public boolean isHasNextPage() {
        return currentPage != null && currentPage < getTotalPage();
    }

    public boolean isHasPrevPage() {
        return currentPage != null && currentPage > 1;
    }

    public Integer getPrevPage() {
        if (currentPage == null || currentPage <= 1) {
            return 1;
        }
        return currentPage - 1;
    }

    public Integer getNextPage() {
        if (currentPage == null || currentPage >= getTotalPage()) {
            return getTotalPage();
        }
        return currentPage + 1;
    }
}
