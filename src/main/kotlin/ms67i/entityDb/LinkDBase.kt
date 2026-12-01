package ms67i.entityDb

import ms67i.DAO.ParametrTable

interface LinkDBase {
    fun getParamTable(): String
    fun paramDAO(): ParametrTable
    fun get(i: Int): Any
    fun set(i: Int, itm: Any)
    fun idName(): String    //имя столбца идентификатора
    fun filterName(): String//имя столбца по которому можно отбирать строки, например проект
    fun id(): Int
    fun filter(): Int
    /**
     * Создание нового элемента с нулевым конструктором на базе имеющегося
     */
    fun newItm(): LinkDBase
}//LinkDBase