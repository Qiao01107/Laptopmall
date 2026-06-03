
package com.laptopmall.page;

public class QueryObject {
    private String keyword;
    private Integer brandId;
    private Integer currentPage = 1;
    private Integer pageSize = 5;

    public QueryObject() {
    }

    public QueryObject(String keyword, Integer brandId) {
        this.keyword = keyword;
        this.brandId = brandId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getBrandId() {
        return brandId;
    }

    public void setBrandId(Integer brandId) {
        this.brandId = brandId;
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
}
