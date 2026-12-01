package ms67i.DAO
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test


class TestUNver {
    @BeforeEach
    fun setUp() {
        println(">>>")
    }

    @AfterEach
    fun tearDown() {
        println(">>>")
    }

    @Test
    fun prnTableListTest() {
        val con = ConnectSecDBase()
        var stbl ="CellError,id:int*p,objToString:varchar0101,typeError:int010"
        assert(con.isTable(ParametrTable(stbl)))
        stbl ="CellError,id:int,objToString:varchar0101,typeError:int010"
        assert(!con.isTable(ParametrTable(stbl)))
        stbl ="CellError,id:int*p,objToString:varchar011,typeError:int010"
        assert(!con.isTable(ParametrTable(stbl)))
        stbl ="CellError,id:int*p,objToString:varchar0101,typeError:varchar0101"
        assert(!con.isTable(ParametrTable(stbl)))
        stbl ="CellError,id:int*p,objToString:varchar0101"
        assert(!con.isTable(ParametrTable(stbl)))
        stbl ="CellError,id:int*p,objToString:varchar0101,typeError:int010,qr:int"
        assert(!con.isTable(ParametrTable(stbl)))
        val s = ParametrTable(stbl)
        s.print()
        val z = ConnectSecDBase().isTable(s)
        println("------>${z}")
        con.close()
//        x.prnTableList()
    }
}