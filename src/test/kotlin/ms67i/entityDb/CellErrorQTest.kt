package ms67i.entityDb

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.getRecordsByIdsResult
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CellErrorQTest {
    @BeforeEach
    fun setUp() {
        println(">>> CellErrorQTest >>>")
    }

    @AfterEach
    fun tearDown() {
        println(">>>")
    }
    @Test
    fun testPrn() {
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        lst.add(CellErrorQ(21,"sdf21zw"))
        val x= ConnectSecDBase()
        val readTable = x.read(lst)
        x.close()
        println("=${readTable}")
        for (e in lst) println("${e.toString()}  ")

    }
    @Test
    fun testA() {
        val a:LinkDBase = CellErrorQ(31,"f251126t")
        val x= ConnectSecDBase()
        val i: Int= x.insert(a)
        x.close()
        println("=${i}")
    }//testA
    @Test
    fun testB() {
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        lst.add(CellErrorQ(71,"sdf21zw"))
        lst.add(CellErrorQ(72,"sdf31zw"))
//        lst.add(CellErrorQ(41,"sdf32zw"))
//        lst.add(CellErrorQ(51,"sdf33zw"))
        val x= ConnectSecDBase()
        val i: Int= x.insert(lst)
        println("save=${i}")
        val readTable = x.read(lst)
        x.close()
        println("read=${readTable}")
        for (e in lst) println("${e.toString()}  ")
    }

    /**
     * Тестовая печать содержимого таблицы CellError базы
     */
    @Test
    fun testC() {
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        lst.add(CellErrorQ(21,"sdf21zw"))
        val x= ConnectSecDBase()
        x.read(lst,15,0)
//        lst.clear()
        val readTable = x.read(lst,"typeError",21)
        x.close()
        println("=${readTable}")
        for (e in lst) println("${e.toString()}  ")
    }

    /**
     * Проверка работоспособности Функционального стиля: runCatching
     */
    @Test
    fun testD() {
        val ids = listOf(2,3,4,33)
        val x= ConnectSecDBase()
        getRecordsByIdsResult(x.connect, ids) .onSuccess { records -> println(records) }
    }
    @Test
    fun testE() {
        val d = CellErrorQ(78, "ee241126eeQ")
        d.id=15
        val x= ConnectSecDBase()
        x.update(d)
        x.close()
    }
    @Test
    fun testF() {
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        val d = CellErrorQ(79, "e22Q")
        d.id=6
        lst.add(d)
        val e = CellErrorQ(79, "eQ")
        e.id=7
        lst.add(e)
        val x= ConnectSecDBase()
        x.update(lst)
        x.close()
    }

}//CellErrorQTest

