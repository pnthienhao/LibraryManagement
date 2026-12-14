package lms.model;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;

/**
 * Search, filter, sort and page state of the catalog. Travels as one request
 * attribute named FILTER.
 */
public class BookFilter implements Serializable {

    public static final int PAGE_SIZE = 8;
    public static final List<String> SORTS = Arrays.asList("newest", "priceAsc", "priceDesc", "titleAsc", "titleDesc");

    private String kw = "";
    private String sort = "newest";
    private String avail = ""; // "", "borrow" or "buy"
    private int cat;           // category id, 0 = all
    private int minPrice = -1; // -1 = field left blank = no limit (0 is a real value)
    private int maxPrice = -1;
    private String priceError = ""; // set when the price range is wrong
    private int page = 1;

    public String getKw() {
        return kw;
    }

    public void setKw(String kw) {
        this.kw = kw;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public String getAvail() {
        return avail;
    }

    public void setAvail(String avail) {
        this.avail = avail;
    }

    public int getCat() {
        return cat;
    }

    public void setCat(int cat) {
        this.cat = cat;
    }

    public int getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(int minPrice) {
        this.minPrice = minPrice;
    }

    public int getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(int maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getPriceError() {
        return priceError;
    }

    public void setPriceError(String priceError) {
        this.priceError = priceError;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    /**
     * URL-encoded query string of the current filter (without action and page).
     */
    public String getQuery() {
        return queryForCat(cat);
    }

    /**
     * Same filter but for another category: used by the category chips.
     */
    public String queryForCat(int categoryId) {
        return "kw=" + encode(kw) + "&cat=" + categoryId + "&sort=" + sort + "&minPrice=" + (minPrice < 0 ? "" : String.valueOf(minPrice))
                + "&maxPrice=" + (maxPrice < 0 ? "" : String.valueOf(maxPrice)) + "&avail=" + avail;
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }
}
