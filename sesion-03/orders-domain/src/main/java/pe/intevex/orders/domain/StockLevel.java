package pe.intevex.orders.domain;

/** Nivel de stock de un producto. Lo usamos para agrupar el catálogo con groupingBy + EnumMap. */
public enum StockLevel {
    OUT_OF_STOCK,
    LOW,
    AVAILABLE;

    public static final int LOW_THRESHOLD = 5;

    public static StockLevel of(int stock) {
        if (stock == 0) return OUT_OF_STOCK;
        return stock <= LOW_THRESHOLD ? LOW : AVAILABLE;
    }
}
