package ms67i.DAO

/**
 * Создан 021126 как список типов колонок таблиц в базе данных
 * для вызова соответствующих функций преобразования
 */
enum class TypeColumnDbase(val isLengh: Boolean) {
    XXXX(false),
    CHAR(true),
    VARCHAR(true),
    VARBINARY(true),
    INT(false),
    NUMERIC(false),// DECIMAL
    FLOAT(false),
    REAL(false),
    DOUBLE(false),
//    CLOB(14),
//    BLOB(15),
    DATE(false),
    TIME(false),
    TIMESTAMP(false),
    SMALLINT(false),
    DATETIME(false),
    BIGINT(false),
    TINYINT(false),
    UUID(false),
//    MONEY(false),
    QQQQ(false)
//    NVARCHAR(11),
//    NTEXT(12),
//    TEXT(13),
    ;
//    abstract fun setDb()
}//TypeColumnDbase