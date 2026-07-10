package com.tienda.inventario.audit;

public final class AuditContext {
    private static final ThreadLocal<AuditData> DATA = new ThreadLocal<>();

    private AuditContext() {}

    public static void set(AuditData data) {
        DATA.set(data);
    }

    public static AuditData get() {
        return DATA.get();
    }

    public static void clear() {
        DATA.remove();
    }
}
