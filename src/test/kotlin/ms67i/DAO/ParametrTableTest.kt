package ms67i.DAO

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ParametrTableTest {
    @BeforeEach
    fun setUp() {
        println(">>> ParametrTableTest >>>")
    }

    @AfterEach
    fun tearDown() {
        println(">>>")
    }

    @Test
    fun TablTestA() {
        val a= ParametrTable("CellError,id:int*ip,objToString:varchar0101,typeError:int010")
        a.print()
//        println("${a.sQLinsertTabl()}")
    }

}