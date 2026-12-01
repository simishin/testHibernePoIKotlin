package ms67i.DAO

import ms67i.DAO.ConnectSecDBase.Companion.typeBase
import ms67i.entityDb.CellErrorQ
import ms67i.entityDb.LinkDBase
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.sql.PreparedStatement
import java.sql.Statement

class ConnectSecDBaseTest {
    @BeforeEach
    fun setUp() {
        println(">>>")
    }

    @AfterEach
    fun tearDown() {
        println(">>>")
    }

    /**
     * Просто список таблиц базы данных
     */
    @Test
    fun prnTableListTest() {
        val x= ConnectSecDBase()
        x.prnTableList()
    }
    @Test
    fun deleteTableTest(){
        val x= ConnectSecDBase()
        val z= x.deleteTable("test_sim1",false)
        assertEquals(-3,x.deleteTable(""))
        assertEquals(-2,x.deleteTable("nottable"))
        assertEquals(-4,x.deleteTable("nottable"))
//        var z= x.deleteTable("test_sim1")
        println(z)
    }//deleteTableTest
    @Test
    fun createTableTest(){
        val stbl ="CellError,id:int*ip,objToString:varchar0101,typeError:int";
        val x= ConnectSecDBase()
        println(">>>> ${typeBase}")
        val prm = ParametrTable(stbl)
        var z= x.createTable(prm,false)
//        z= x.deleteTable()
        println(z)
        x.close()
    }//createTableTest

    @Test
    fun insertTableTest(){
        val d = CellErrorQ(12, "ee241126eeX")
        val stbl = d.getParamTable()
        val prm = ParametrTable(stbl)
//        val sql =  prm.sQLinsertTabl()
        val sql = d.paramDAO().insertSql
        println(sql)
        val x= ConnectSecDBase()
        val stmt:PreparedStatement  = x.connect.prepareStatement(sql)
        for (i in 1 until prm.countCol+1){
            println(">>${i}: ${prm.lst[i].type.name} ${d.get(i)}")
            when(prm.lst[i].type){
                TypeColumnDbase.INT-> {
                    val  x: Int= d.get(i) as Int
                    stmt.setInt(i,x)
                }
                TypeColumnDbase.VARCHAR->stmt.setString(i,d.get(i) as String)
                else -> {}
            }
        }
//        stmt.setString(1, "rheeerts")
//        stmt.setInt(2,789)
        stmt.executeUpdate();
        x.close()
    }//insertTableTest

    /**
     * Чтение содержимого таблицы
     */
    @Test
    fun selectAllTableTest() {
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        lst.add(CellErrorQ(21,"sdf21zw"))
        val x= ConnectSecDBase()
//        val readTable = x.read(lst,15,0)
        val readTable = x.read(lst)
        x.close()
        println("=${readTable}")
        for (e in lst) println("${e.toString()}  ")
    }//selectAllTableTest

    @Test
    fun selectAllTableTestSq() {
//        val d = CellErrorQ()
//        val stbl = d.getParamTable()
//        val prm = ParametrTable(stbl)
//        val sql =  prm.sQLselectAllRecord()
//        println(sql)
//        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
//        lst.add(d)
//        val x= ConnectSecDBase()
//        val readTable = x.read(lst)
//        x.close()
//        println("=${readTable}")
//        for (e in lst) println("${e.toString()}  ")
    }//selectAllTableTestSq
     @Test
     fun updateTest(){
         val d = CellErrorQ(78, "ee241126eeQ")
         d.id=12
         val x= ConnectSecDBase()
         x.update(d)
     }

}//ConnectSecDBaseTest