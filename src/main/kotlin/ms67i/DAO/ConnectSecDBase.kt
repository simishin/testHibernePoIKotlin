package ms67i.DAO

import ms67i.entityDb.LinkDBase
import ms67i.utils.ExitSystemProg.isNoHome
import java.sql.*
import java.io.FileInputStream
import java.io.IOException
import java.util.*
import kotlin.system.exitProcess

/**
 * Создан 301026 как развитие object ConnectDb
 * для организации подключения к двум базам данных
 * Типы ошибок:
 * ClassNotFoundException не может найти нужный класс
 * NoSuchMethodException возникает при попытке вызвать метод, не существующий в классе.
 * InvocationTargetException Если вызываемый метод или конструктор выдаёт исключение;
 * InstantiationException возникает при попытке создать экземпляр класса с помощью метода Class.newInstance()
 * IllegalAccessException когда приложение пытается получить доступ к полю, методу или конструктору,
 * но выполняемый в данный момент метод не имеет необходимых прав доступа
 * SQLException
 */
class ConnectSecDBase {//ConnectSecDBase
    var connect:Connection
    init {
        if (!sets){
            println("ConnectSecDBase isNot initialized from data base (file: connectDB.properties)")
            exitProcess(2)
        }
        when(typeBase){
            0->Class.forName("org.postgresql.Driver").getDeclaredConstructor().newInstance();
            else -> Class.forName("net.sourceforge.jtds.jdbc.Driver").getDeclaredConstructor().newInstance();
        }
        connect = DriverManager.getConnection(url, username, password)
    }//init
    companion object{
        var username: String=""
        var password: String=""
        var url: String=""
        var typeBase: Int=0
        val sets = sete()
        fun sete(): Boolean {
            val props = Properties()
            val file = "../../input/connectDB.properties" //находится в корне вместе с pom.xml
                try {
                FileInputStream(file).use { input ->
                    props.load(input)
                    typeBase = when(props.getProperty("type")){
                        "postgresql" -> 0
                        "mssql" ->1
                        else -> -1
                    }
                    username = props.getProperty("username","")
                    password = props.getProperty("password","")
                    url = props.getProperty("url","")
                }

            } catch (e: IOException) { e.printStackTrace() }
            println("Connect set:$typeBase $username:$password > $url")
            return typeBase>=0 && !username.isEmpty() && !password.isEmpty() && !url.isEmpty()
        }//init
    }//companion

    fun close(){ if (!connect.isClosed) connect.close() }

    fun prnTableList(){
        if (connect.isClosed){
            println("Connect is CLOSE")
            return
        }
        var i=0
        try {
            val meta = connect.getMetaData()
            val catalog: String? = null
            val schemaPattern: String? = null
            val tableNamePattern: String? = null
            val types = arrayOf<String?>("TABLE")
            val rsTables = meta.getTables(catalog, schemaPattern, tableNamePattern, types)

            println(" TABLE: ")
            while (rsTables.next()) {
                val tableName = rsTables.getString(3)
                println("${i++}: " + tableName)
            }//while
        } catch (e: SQLException) {
            println("!!!!! failed...")
            println(e)
        }
        finally {
            connect.close()
            println("Conect CLOSE/ tables: ${i}")
        }
    }//prnTableList
    /**
     * Очистка содержимого таблицы
     */
    fun clearTable(itm: LinkDBase):Int {
        if (connect.isClosed) return -4
        var rez=0
        val sql = "DELETE TABLE ${itm.paramDAO().tabName}"
        try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        }
        return rez
    }//clearTable

    /**
     * Удаление записей
     */
    fun deleteRecord(itm: LinkDBase, nameWh: String="", idWh: Int=-1): Int{
        if (connect.isClosed) return -4
        var rez=0
        val sql = if (nameWh.isEmpty())
            "DELETE FROM ${itm.paramDAO().tabName} WHERE ${itm.idName()} = ${itm.id()}"
            else
            "DELETE FROM ${itm.paramDAO().tabName} WHERE ${nameWh} = ${idWh}"
        try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        }
        return rez
    }//deleteRecord

    private fun executeModifi(sql: String): Int{
        var rez=0
        return try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
            rez
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
             -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
             -1
        }
    }//executeModifi

    /**
     * Удаление таблицы из базы данных
     * Параметр: имя таблицы
     * Результат: ИСТИНА, если нормально удалилась
     */
    fun deleteTable(itm: LinkDBase):Int {
        if (connect.isClosed) return -4
        val sql = "DROP TABLE ${itm.paramDAO().tabName}"
        return executeModifi(sql)
    }//deleteTable

    fun deleteTable(name:String):Int {
        if (connect.isClosed) return -4
        val sql = "DROP TABLE ${name}"
        return executeModifi(sql)
    }//deleteTable

    /**
     * Удаление таблицы из базы данных
     * Параметр: имя таблицы
     * Результат: ИСТИНА, если нормально удалилась
     */
    fun deleteTable(name:String, close: Boolean=true):Int {
        if (name.isEmpty()) return -3
        if (connect.isClosed) return -4
//    val sql = "DELETE FROM '$name'"
        val sql = "DROP TABLE $name"
        val statement: Statement = connect.createStatement()
        try {
            val rowsCount: Int = statement.executeUpdate(sql)
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        } finally {
            if (close){connect.close(); println("Conect CLOSE")}
        }
        return 1
    }//deleteTable

    /**
     * Создание таблицы базы данных
     * Параметр: имя таблицы, строка параметров полелй
     * Результат: ИСТИНА, если нормально создалась
     */
    fun createTable(paramTable: ParametrTable, close: Boolean=true): Int{
        if ( paramTable.tabName.isEmpty()) return -3
        if (connect.isClosed) return -4
        //проверяем дальше соответствие полей
        val sql = paramTable.sQLcreateTabl(typeBase)
        val statement: Statement = connect.createStatement()
        try {
            val rowsCount: Int = statement.executeUpdate(sql)
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        } finally {
            if (close){connect.close(); println("Conect CLOSE")}
        }
        return 1
    }//createTable

    /**
     * Проверяет наличие таблицы и соответствие ее структуры
     * @param paramTable информация о таблице
     * @return ИСТИНА если таблица существует и структура соответствует
     * Результат: -1 если не найдена, 0 если не совпадает, 1 если нормально
     */
    fun isTable(paramTable: ParametrTable): Boolean {
        if (paramTable.tabName.isEmpty()) { return false }
        var meta: DatabaseMetaData? = null
        try {
            meta = connect.getMetaData()
            val catalog: String? = null
            val schemaPattern: String? = null
            val tableNamePattern: String? = null
            val types = arrayOf<String?>("TABLE")
            val rsTables = meta!!.getTables(catalog, schemaPattern, tableNamePattern, types)
            var nx = false
            var tableName: String? = null
            //перебираю таблицы
            while (rsTables.next()) {
                tableName = rsTables.getString(3)
                if (paramTable.tabName.equals(tableName,true)) {
                    nx = true
                    break
                }
            }
            if (!nx) { println("\nTable not faund: ${paramTable.tabName}");return true }
            //проверяем дальше соответствие полей
            val columnNamePattern: String? = null
            val rsColumns = meta.getColumns(catalog, schemaPattern, tableName, columnNamePattern)

            var i= paramTable.lst.size
            while (rsColumns.next()) {
                i--
                if (i<0) {//таюлица меньше макета
                    println("Smol parameter Table")
                    return false
                }
                val columnName = rsColumns.getString("COLUMN_NAME")
                val columnType = rsColumns.getString("TYPE_NAME")
                val columnSize = rsColumns.getInt("COLUMN_SIZE")

                if( !paramTable.analizColumn(columnName, columnType, columnSize)) {
                    println(columnName + " - " + columnType + "(" + columnSize + ")")
                    return false
                }
            }//while
            if (i>0) {//таюлица больше макета
                println("More parameter Table")
                return false
            }
            //проверка первичного ключа
            var rez = true
            val rsPK = meta.getPrimaryKeys(catalog, schemaPattern, tableName)
            while (rsPK.next()) {
                val primaryKeyColumn = rsPK.getString("COLUMN_NAME")
                rez = rez && paramTable.analizColumnPrKey(primaryKeyColumn)
                if (!rez) println("\tPrimary Key Column: ${primaryKeyColumn} NOT found" )
            }
            return rez
        } catch (e: SQLException) { throw RuntimeException(e) }
    } //isTable

    fun update(itms: MutableList<LinkDBase>): Int {
        if (connect.isClosed) return -4
        val itme=itms.first()
        val sql =  itme.paramDAO().updateSql
        val i = itme.paramDAO().countCol+1
        println(">>>update $i: $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
                    getObject(itm,stmt)
                    stmt.setInt(i,itm.id())
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            connect.rollback()  //откат транзакции
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        }
        return rez
    }//update

    fun update(itm: LinkDBase): Int {
        if (connect.isClosed) return -4
        val sql =  itm.paramDAO().updateSql
        val i = itm.paramDAO().countCol+1
        println(">>>update $i: $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                getObject(itm,stmt)
                stmt.setInt(i,itm.id())
                rez=stmt.executeUpdate()
            }
            connect.commit()
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            connect.rollback()  //откат транзакции
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        }
        return rez
    }//update
    /**
     *
     */
    fun insert(itm: LinkDBase): Int {
        if (connect.isClosed) return -4
        val sql =  itm.paramDAO().insertSql
        println("=>>> ${sql}")
        var rowsCount: Int = -1
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                    rowsCount = getObject(itm,stmt).executeUpdate()
                }
            connect.commit()
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        }
        return rowsCount
    }//saveQ
    fun insert(itms: MutableList<LinkDBase>): Int{
        if (itms.isEmpty()) return -5
        if (connect.isClosed) return -4
        val sql = itms.first().paramDAO().insertSql
        var rowsCount: Int = -1
        println("=>>> ${sql}")
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                    for (itm in itms) getObject(itm,stmt).addBatch()
                    rowsCount = stmt.executeBatch().sum()
                }
            connect.commit()
        } catch (e: SQLException) {
            println("failed:(${e.getSQLState()})>>>${sql}<<<")
            println(e)
            connect.rollback()  //откат транзакции
            return -2
        } catch (ex: Exception) {
            println("Connection failed...")
            println(ex)
            return -1
        } finally {
//            if (close){connect.close(); println("Conect CLOSE")}
        }
        return rowsCount
    }//saveAll
    /**
     * Чтение содержимого таблицы
     */

    /**
     * Чтение таблицы данных.
     * Исходные данные: массив элементов содержащий один элемент по которому определяется класс
     * Результат: количество считанных объектов или отрицательный код ошибки
     */

    fun read(itms: MutableList<LinkDBase>, limit: Int=-1, offset: Int=-1): Int{
        if (itms.isEmpty()) return -5
        val itm = itms.first()
        if (connect.isClosed) return -4
        val ss= if (limit > 0) when(typeBase){
            0-> "ORDER BY id LIMIT $limit OFFSET $offset"
            else -> "ORDER BY id OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        itms.clear()
        connect.createStatement().executeQuery("SELECT * FROM ${prm.tabName} $ss")
            .use { rs-> while (rs.next()) itms.add( setObject(itm, rs))}
        return itms.size
    }//readTable-------------------------------------------------------

    fun read(itms: MutableList<LinkDBase>, nameWh: String, idWh: Int, limit: Int=-1, offset: Int=-1): Int{
        if (nameWh.isEmpty() or ( idWh <0 )) return -6
        if (itms.isEmpty()) return -5
        val itm = itms.first()
        if (connect.isClosed) return -4
        val ss= if (limit > 0) when(typeBase){
            0-> "ORDER BY id LIMIT $limit OFFSET $offset"
            else -> "ORDER BY id OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        itms.clear()
        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} WHERE $nameWh = $idWh $ss")
            .use { rs-> while (rs.next()) itms.add( setObject(itm, rs))}
        return itms.size
    }//readTable-------------------------------------------------------
}//class ConnectSecDBase ==============================================

/**
 * Вспомогательная функция для чтения данных из базы
 * вызывается из: read lin 455
 */
private fun setObject(itmb: LinkDBase, resultSet: ResultSet):LinkDBase{
    val itm = itmb.newItm()  //создание нового элемента
    val prm = itm.paramDAO()
    for (i in 0 until prm.lst.size){
        when(prm.lst[i].type){
            TypeColumnDbase.INT->   itm.set(i, resultSet.getInt(i+1))
            TypeColumnDbase.TINYINT-> itm.set(i,resultSet.getByte(i+1))
            TypeColumnDbase.BIGINT-> itm.set(i,resultSet.getLong(i+1))
            TypeColumnDbase.FLOAT-> itm.set(i,resultSet.getFloat(i+1))
            TypeColumnDbase.REAL->  itm.set(i,resultSet.getFloat(i+1))
            TypeColumnDbase.DOUBLE-> itm.set(i,resultSet.getDouble(i+1))
            TypeColumnDbase.VARCHAR->itm.set(i,resultSet.getString(i+1))
            TypeColumnDbase.CHAR->itm.set(i,resultSet.getString(i+1))
            else -> {}
        }//when
    }//for
    return itm
}//setObject
/**
 * Вспомогательная функция для чтения данных из базы
 * вызывается из: save lin 394
 */
private fun getObject(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
    var i=0
    val prm = itm.paramDAO()
    for (e in prm.lst){
        if (e.identity) continue
        i++
        if (i > prm.countCol) break
        println(">>${i}: ${prm.lst[i].type.name} ${itm.get(i)}")
        when(prm.lst[i].type){
            TypeColumnDbase.INT-> stmt.setInt(i,itm.get(i) as Int)
            TypeColumnDbase.TINYINT-> stmt.setByte(i,itm.get(i) as Byte)
            TypeColumnDbase.BIGINT-> stmt.setLong(i,itm.get(i) as Long)
            TypeColumnDbase.FLOAT-> stmt.setFloat(i,itm.get(i) as Float)
            TypeColumnDbase.REAL-> stmt.setFloat(i,itm.get(i) as Float)
            TypeColumnDbase.DOUBLE-> stmt.setDouble(i,itm.get(i) as Double)
            TypeColumnDbase.VARCHAR->stmt.setString(i,itm.get(i) as String)
            TypeColumnDbase.CHAR->stmt.setString(i,itm.get(i) as String)
            else -> {}
        }//when
    }//for columns
    return stmt
}
//--------------------------------------------------
fun getRecordsByIds(connection: Connection, ids: List<Long>): List<Map<String, Any>> {
    val sql = "SELECT id, name, email FROM users WHERE id IN (${ids.joinToString(",") { "?" }})"

    return try {
        connection.use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                ids.forEachIndexed { index, id ->
                    stmt.setLong(index + 1, id)
                }

                stmt.executeQuery().use { rs ->
                    val records = mutableListOf<Map<String, Any>>()
                    while (rs.next()) {
                        records += mapOf(
                            "id" to rs.getLong("id"),
                            "name" to rs.getString("name"),
                            "email" to rs.getString("email")
                        )
                    }
                    records
                }
            }
        }
    } catch (e: SQLException) {
        // Логирование с контекстом
        println("SQL error: ${e.message}")
        e.printStackTrace()

        // Здесь можно выбросить своё доменное исключение или вернуть пустой список
        emptyList()
    }
}//getRecordsByIds

/**
 * Функциональный стиль: runCatching
 * Если вы предпочитаете функциональный стиль и хотите получить
 * Result<List<...>, SQLException>:
 */
/*
Использование:
getRecordsByIdsResult(conn, ids)
    .onSuccess { records -> /* обработка */ }
    .onFailure { e: SQLException -> /* обработка ошибки */ }
    Exzample:
fun test(){
    val ids = listOf(2,3,4,33)
    val x= ConnectSecDBase()
    getRecordsByIdsResult(x.connect, ids) .onSuccess { records -> println(records) }
}
*/
fun getRecordsByIdsResult(connection: Connection, ids: List<Int>): Result<List<Map<String, Any>>> {
    return kotlin.runCatching {
        val sql = "SELECT id, objToString, typeError FROM CellError WHERE id IN (${ids.joinToString(",") { "?" }})"
        println("=>$sql")
        connection.use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                ids.forEachIndexed { i, id -> stmt.setInt(i + 1, id) }
                stmt.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(mapOf(
                                "id" to rs.getInt("id"),
                                "objToString" to rs.getString("objToString"),
                                "typeError" to rs.getInt("typeError")
                            ))
                        }
                    }
                }
            }
        }
    }
}//getRecordsByIdsResult

