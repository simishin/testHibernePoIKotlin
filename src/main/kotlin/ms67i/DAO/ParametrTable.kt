package ms67i.DAO

/** create 011225. предназначен для формирования строки SQL создания таблицы, анализа структуры существующей таблицы
 * возможно помощи и связку полей классов с таблицами баз данных.
 * внешние связи класса только через строку и логические состояния
 * name:type010*p,name:type*p,name:type010,name:type010*p
 * String stbl ="CellError,id:int*p,objToString:varchar0101,typeError:int010";
 *
 * класс знает только строку инициализации от рабочего класса и возвращает строку SQL
 */
class ParametrTable @JvmOverloads constructor(paramTable: String) { //class AnalizSQL
    val tabName: String //имя таблицы
    val lst: MutableList<ColumnTableDBase> = ArrayList<ColumnTableDBase>() //список полей таблицы
    val countCol: Int //количество полей не являющимися первичными ключами
    val insertSql: String
    val updateSql: String
    init {
        var ki: Int
        var ka: Int
        var kb: Int
        var kc: Int
        var kd: Int
        var sl: String?
        val ke = paramTable.length
        kd = paramTable.indexOf(",")
        tabName = paramTable.substring(0, kd)
        var count=0
        lst.clear() //++081225
        while (kd < ke) {
            var type: String = ""
            var len: Int = -1
            var primaryKey: Boolean = false
            var nullable: Boolean = false
            var unique: Boolean = false
            var identity: Boolean = false

            ki = kd + 1
            ka = paramTable.indexOf(":", ki) + 1
            if (ka <= 0) break
            var name: String = paramTable.substring(ki, ka - 1);
            ki = ka
            kb = paramTable.indexOf("0", ki)
            kc = paramTable.indexOf("*", ki)
            kd = paramTable.indexOf(",", ki)
            if (kd < 0) kd = ke
            if (kd > kc && kc > 0) { // yes *
                if (kd > kb && kb > 0) { // yes 0
                    type = paramTable.substring(ka, kb).uppercase()
                    sl = paramTable.substring(kb, kc)
                    len = sl.toInt()
                } else { // not 0
                    type = paramTable.substring(ka, kc).uppercase()
                }
                ki = paramTable.indexOf("i", kc)
                if (ki > 0 && ki < kd) identity = true
                ki = paramTable.indexOf("n", kc)
                if (ki > 0 && ki < kd) nullable = true
                ki = paramTable.indexOf("u", kc)
                if (ki > 0 && ki < kd) unique = true
                ki = paramTable.indexOf("p", kc)
                if (ki > 0 && ki < kd) primaryKey = true
            } else { // not *
                if (kd > kb && kb > 0) { // yes 0
                    type = paramTable.substring(ka, kb).uppercase()
                    sl = paramTable.substring(kb, kd)
                    len = sl.toInt()
                } else { // not 0
                    type = paramTable.substring(ka, kd).uppercase()
                }
            }
            var typeEn = TypeColumnDbase.QQQQ
            try {
                typeEn = TypeColumnDbase.valueOf(type)
            } catch (e: IllegalArgumentException) {}
            if (!identity) count++
            lst.add(ColumnTableDBase(name, typeEn, len, primaryKey, nullable, unique, identity))
        }//while
        countCol=count
        //insert SQL
        val rez = StringBuilder("INSERT INTO " + tabName + " ( ")
        for (q in lst) if (!q.identity) {
            rez.append(q.name).append(", ")
        }
        rez.deleteCharAt(rez.length - 2)
        rez.append(") VALUES (")
        rez.append("?, ".repeat(count-1))
        rez.append("?);")
        insertSql=rez.toString()
        //update
        var prKey=""
        val upstr =StringBuilder("UPDATE " + tabName + " SET ")
        for (q in lst) if (!q.identity && !q.primaryKey) {
            upstr.append(q.name).append(" = ?, ")

        } else prKey=q.name
        upstr.deleteCharAt(upstr.length - 2)
        upstr.append(" WHERE ${prKey} = ?;")
        updateSql=upstr.toString()
        //select
    }//init

    /**
     * Печать списка полей таблицы
     */
    fun print() {
        println("Tabl {$tabName}  size ${lst.size}  count:$countCol " +
                "\n$insertSql \n$updateSql"  )
        for (q in lst) {
            println(
                " \t" + q.name + " \t" + q.type + "  \t" + q.len + " \t <" + (if (q.identity) 'I' else ' ') +
                        (if (q.unique) 'u' else ' ') + (if (q.nullable) 'N' else ' ') + (if (q.primaryKey) 'P' else ' ') + ">"
            )
        }
    } //print

    /**
     * Создание строки SQL для генерации таблицы
     * @return
     */
    fun sQLcreateTabl(typeBase: Int): String {
        val rez =
            StringBuilder("CREATE TABLE " + tabName + " ( ")
        for (q in lst) {
            rez.append(q.name + " ")
            if (typeBase==0) {
                if (q.identity){
                    when(q.type){
                        TypeColumnDbase.SMALLINT -> rez.append("SMALLSERIAL")
                        TypeColumnDbase.INT -> rez.append("SERIAL")
                        TypeColumnDbase.BIGINT -> rez.append("BIGSERIAL ")
                        else -> rez.append(q.type)
                    }
                } else rez.append(q.type)
                if (q.len > 0 && q.type.isLengh) rez.append("(" + q.len + ")")
            } else {
                rez.append(q.type)
                if (q.len > 0 && q.type.isLengh) rez.append("(" + q.len + ")")
                if (q.identity) rez.append(" IDENTITY")
            }
            if (q.unique) rez.append(" UNIQUE")
            if (q.nullable) rez.append(" NOT NULL")
            if (q.primaryKey) rez.append(" PRIMARY KEY")
            rez.append(", ")
        }
        rez.deleteCharAt(rez.length - 2)
        rez.append(");")
        return rez.toString()
    } //getSQLcreateTabl


    /**
     * Call from class ConnectSecDBase fun isTable
     */
    fun analizColumn(columnName: String, columnType: String, columnSize: Int): Boolean {
        for (e in lst) if (e.name.equals(columnName, ignoreCase = true)) {
            if (e.type== detectTypeColummnTableSQL(columnType)) {
                if (e.type != TypeColumnDbase.VARCHAR) return true
                if (e.len == columnSize) return true
                else return false
        }}
        return false
    }//analizColumn

    /**
     * Call from class ConnectSecDBase fun isTable
     */
    fun analizColumnPrKey(columnName: String): Boolean {
        for (e in lst) if (e.name.equals(columnName, ignoreCase = true)) {
            if (e.primaryKey) return true
            else return false
        }
        return false
    }//analizColumnPrKey
}//class ParametrTable
/**
 * Call from local fun analizColumn
 */
fun detectTypeColummnTableSQL(typ: String): TypeColumnDbase{
    return when{
        typ.startsWith("REAL",true) ->  TypeColumnDbase.REAL //REAL
        typ.startsWith("VARCHAR",true) ->TypeColumnDbase.VARCHAR  //VARCHAR
        typ.startsWith("VARBINARY",true) ->TypeColumnDbase.VARBINARY    //VARBINARY
        typ.startsWith("character",true) ->TypeColumnDbase.CHAR   //character
        typ.startsWith("CHAR",true) ->  TypeColumnDbase.CHAR //CHAR
        typ.startsWith("CLOB",true) ->  TypeColumnDbase.XXXX //CLOB
        typ.startsWith("DECIMAL",true) ->TypeColumnDbase.NUMERIC  //DECIMAL
        typ.startsWith("DATETIME",true) ->TypeColumnDbase.DATETIME //DATETIME
        typ.startsWith("DATE",true) ->  TypeColumnDbase.DATE //DATE
        typ.startsWith("DOUBLE",true) ->TypeColumnDbase.FLOAT   //DOUBLE
        typ.startsWith("FLOAT8",true) ->TypeColumnDbase.FLOAT   //FLOAT8
        typ.startsWith("FLOAT4",true) ->TypeColumnDbase.FLOAT   //FLOAT4
        typ.startsWith("FLOAT",true) -> TypeColumnDbase.FLOAT    //FLOAT
        typ.startsWith("INTEGER",true) ->TypeColumnDbase.INT  //INTEGER
        typ.startsWith("interval",true) ->TypeColumnDbase.XXXX //interval
        typ.startsWith("INT8",true) ->  TypeColumnDbase.BIGINT //INT8
        typ.startsWith("INT4",true) ->  TypeColumnDbase.INT//INT4
        typ.startsWith("INT2",true) ->  TypeColumnDbase.SMALLINT //INT2
        typ.startsWith("INT",true) ->   TypeColumnDbase.INT  //INT
        typ.startsWith("TEXT",true) ->  TypeColumnDbase.VARCHAR //TEXT
        typ.startsWith("TINYINT",true) ->TypeColumnDbase.TINYINT  //TINYINT
        typ.startsWith("timestamptz",true) ->TypeColumnDbase.XXXX  //timestamptz
        typ.startsWith("TIMESTAMP",true) ->TypeColumnDbase.TIMESTAMP    //TIMESTAMP
        typ.startsWith("TIME",true) ->  TypeColumnDbase.TIME //TIME
        typ.startsWith("NUMERIC",true) ->TypeColumnDbase.NUMERIC  //NUMERIC
        typ.startsWith("NVARCHAR",true) ->TypeColumnDbase.VARCHAR //NVARCHAR
        typ.startsWith("NTEXT",true) -> TypeColumnDbase.VARCHAR    //NTEXT
        typ.startsWith("BOOLEAN",true) ->TypeColumnDbase.TINYINT  //BOOLEAN
        typ.startsWith("BOOL",true) ->  TypeColumnDbase.TINYINT //BOOL
        typ.startsWith("BLOB",true) ->  TypeColumnDbase.XXXX //BLOB
        typ.startsWith("BIGINT",true) ->TypeColumnDbase.BIGINT   //BIGINT
        typ.startsWith("bigserial",true) ->TypeColumnDbase.XXXX    //bigserial
        typ.startsWith("bytea",true) -> TypeColumnDbase.TINYINT    //bytea
        typ.startsWith("LONGBLOB",true) ->TypeColumnDbase.XXXX //LONGBLOB
        typ.startsWith("LONGTEXT",true) ->TypeColumnDbase.XXXX //LONGTEXT
        typ.startsWith("money",true) -> TypeColumnDbase.NUMERIC    //money
        typ.startsWith("GUID",true) ->  TypeColumnDbase.XXXX //GUID
        typ.startsWith("GEOMETRY",true) ->TypeColumnDbase.XXXX //GEOMETRY
        typ.startsWith("GEOGRAPHY",true) ->TypeColumnDbase.XXXX    //GEOGRAPHY
        typ.startsWith("SMALLINT",true) ->TypeColumnDbase.SMALLINT //SMALLINT
        typ.startsWith("smallserial",true) ->TypeColumnDbase.SMALLINT  //smallserial
        typ.startsWith("serial",true) ->TypeColumnDbase.INT   //serial
        typ.startsWith("JSON",true) ->  TypeColumnDbase.VARCHAR //JSON
        typ.startsWith("JSONB",true) -> TypeColumnDbase.VARBINARY    //JSONB
        typ.startsWith("UNIQUEIDENTIFIER",true) ->  TypeColumnDbase.UUID //UUID
        typ.startsWith("UUID",true) ->  TypeColumnDbase.UUID //UUID
        typ.startsWith("array",true) -> TypeColumnDbase.XXXX    //array
        typ.startsWith("ENUM",true) ->  TypeColumnDbase.XXXX //ENUM
        else -> TypeColumnDbase.QQQQ
    }//when
}//detectTypeColummnTableSQL

