package util.paging;

public final class Pageable {

    private final int pageNumber;
    private final int  pageSize;

    public Pageable(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getOffset()
    {
        return (long) pageNumber*pageSize ;
    }

    public static long numberOfPages(long totalNumberOfElements,int pageSize)
    {
        if(totalNumberOfElements < 0)
        {
            throw new IllegalArgumentException("Numarul total al elementelor nu poate fi negativ !");
        }
        if(pageSize <= 0)
        {
            throw new IllegalArgumentException("Marimea paginilor trebuie sa fie pozitiva !");
        }
        return (totalNumberOfElements + pageSize -1)/pageSize;
    }
}
