package ms67i.DAO

data class ColumnTableDBase(
    val name: String,           //наименование столбца
    val type: TypeColumnDbase,  //тип данных в столбце
    val len: Int,               //длинна символьного поля
    val primaryKey: Boolean,    //первичный ключ
    val nullable: Boolean,      //допускающий значение null
    val unique: Boolean,        //уникальное значение
    val identity: Boolean,// автоинкремента для идентификаторов
    )
