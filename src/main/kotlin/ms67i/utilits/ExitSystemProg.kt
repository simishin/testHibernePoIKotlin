package ms67i.utils

import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.io.InputStreamReader


object ExitSystemProg {
    /**
     * Копирование файла функцией системы
     */
    fun systemCopyFile(inFile: String, outFile: String): Boolean{
        if (inFile.isEmpty() or outFile.isEmpty()) return false
        val  process = Runtime.getRuntime().exec(arrayOf("cp", inFile, outFile))
        val  result = process.waitFor()
        return result == 0
    }//-------------------------------------------------------------------

    //TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
    fun exitExtPrj(){
        println("Запуск внешеного приложения из " + System.getProperty("user.dir"))
        val exitVal: Int //переменная для кода завершения работы приложения

        // что нужно запустить программу ls с параметрами -l /dev
        val ar1 = "java"
        val ar2 = "-jar"
        val ar3 = "/home/CONSTELLATION.LOCAL/mishin/artifacts/translateXlsxToJson.jar"
        var ar4 = "/home/CONSTELLATION.LOCAL/mishin/workdata/os.xlsx"


        //        ar4=null;
        //проверка на существование
        var fileJar = File(ar3)
        if (!fileJar.exists()) {
            println("File " + ar3 + " not found")
            return
        }
        if (ar4 == null) ar4 = ""
        if (!ar4.isEmpty()) {
            fileJar = File(ar4)
            if (!fileJar.exists()) {
                println("File " + ar4 + " Not found")
                return
            }
        }
        val procBuilder = ProcessBuilder(ar1, ar2, ar3, ar4)


        // перенаправляем стандартный поток ошибок на
        // стандартный вывод
        procBuilder.redirectErrorStream(true)

        // запуск программы
        try {
            val process = procBuilder.start()
            // читаем стандартный поток вывода
            // и выводим на экран
            val stdout = process.getInputStream()
            val isrStdout: InputStreamReader = InputStreamReader(stdout)
            val brStdout = BufferedReader(isrStdout)

            var line: String? = null
            while ((brStdout.readLine().also { line = it }) != null) {
                println(line)
            }

            // ждем пока завершится вызванная программа
            // и сохраняем код, с которым она завершилась в
            // в переменную exitVal
            exitVal = process.waitFor()
        } catch (e: IOException) {
            throw RuntimeException(e)
        } catch (e: InterruptedException) {
            throw RuntimeException(e)
        }
        println("кода завершения работы приложения " + exitVal)
    }//exit --------------------------------------------------------------

    fun dir(ph: String="../../ProjectJava/Artifacts"){
        println("Запуск внешеного приложения из " + System.getProperty("user.dir"))
        val exitVal: Int //переменная для кода завершения работы приложения
        val procBuilder = ProcessBuilder("ls", "-l", ph)
        // перенаправляем стандартный поток ошибок на стандартный вывод
        procBuilder.redirectErrorStream(true)
        // запуск программы
        try {
            val process = procBuilder.start()
            // читаем стандартный поток вывода
            // и выводим на экран
            val stdout = process.getInputStream()
            val isrStdout: InputStreamReader = InputStreamReader(stdout)
            val brStdout = BufferedReader(isrStdout)

            var line: String? = null
            while ((brStdout.readLine().also { line = it }) != null) {
                println(line)
            }

            // ждем пока завершится вызванная программа
            // и сохраняем код, с которым она завершилась в
            // в переменную exitVal
            exitVal = process.waitFor()
        } catch (e: IOException) {
            throw RuntimeException(e)
        } catch (e: InterruptedException) {
            throw RuntimeException(e)
        }
        println("кода завершения работы приложения " + exitVal)
    }//dir-------------------------------------------------------------------

    fun testExistExtProg(inFile: String=""){
        val exitVal: Int
        val ar1 = "java"
        val ar2 = "-jar"
        val ar3 = "../../ProjectJava/Artifacts/xlsxToJson.jar"
        var ar4 = "/home/CONSTELLATION.LOCAL/mishin/workdata/os.xlsx"

        var fileJar = File(ar3)
        if (!fileJar.exists()) {
            println("File " + ar3 + " not found")
            return
        }
        if (inFile.isEmpty()) ar4 ="-h"
        else {
            ar4 ="../0workdata/$inFile"
            fileJar = File(ar4)
            if (!fileJar.exists()) {
                println("File " + ar4 + " Not found")
                return
            }
        }
//        if (ar4 == null) ar4 = ""
//        if (!ar4.isEmpty()) {
//            fileJar = File(ar4)
//            if (!fileJar.exists()) {
//                println("File " + ar4 + " Not found")
//                return
//            }
//        }

        val procBuilder = ProcessBuilder(ar1, ar2, ar3, ar4)
        // перенаправляем стандартный поток ошибок на
        // стандартный вывод
        procBuilder.redirectErrorStream(true)

        // запуск программы
        try {
            val process = procBuilder.start()
            // читаем стандартный поток вывода
            // и выводим на экран
            val stdout = process.getInputStream()
            val isrStdout: InputStreamReader = InputStreamReader(stdout)
            val brStdout = BufferedReader(isrStdout)

            var line: String? = null
            while ((brStdout.readLine().also { line = it }) != null) {
                println(line)
            }

            // ждем пока завершится вызванная программа
            // и сохраняем код, с которым она завершилась в
            // в переменную exitVal
            exitVal = process.waitFor()
        } catch (e: IOException) {
            throw RuntimeException(e)
        } catch (e: InterruptedException) {
            throw RuntimeException(e)
        }
        println("кода завершения работы приложения " + exitVal)
    }//testExistExtProg ----------------------------------------------------------

    /**
     * Сервисная функция определения места запуска приложения для задания путей к внешним приложениям
     * ИСТИНА- если запуск идет с рабочего компьютера
     */
    @JvmStatic
    fun isNoHome(): Boolean{
        return System.getProperty("user.name").contains("mishin@CONSTELLATION.LOCAL")
    }
    /**
     * Сервисная функция определения места запуска приложения для задания путей к внешним приложениям
     * на основании анализа системного поля "user.name"
     */
    fun isLocalStart(): Int{
        return when{
            System.getProperty("user.name").contains("sim") -> 1
            System.getProperty("user.name").contains("mishin@CONSTELLATION.LOCAL") -> 2
            else -> 0
        }
    }
    /**
     * Имя и путь к внешнему JAR файлу (преобразования)
     */
    fun pathJar(): String{
        return when(isLocalStart()){
            1-> "../../ProjectJava/Artifacts/xlsxToJson.jar"
            2->"../Artifacts/xlsxToJson.jar"
            else -> ""
        }
    }
    /**
     * Строка с именем файла исходных данных в зависимости от места запуска
     */
    fun pathFileIn(fileName: String="simish.xlsx"): String{
        if (fileName.isEmpty()) return "%"
        return when(isLocalStart()){
//            1-> "/home/CONSTELLATION.LOCAL/mishin/workdata/$fileName"
            1-> "../../input/$fileName"
            2-> "../../input/$fileName"
            else -> ""
        }
    }
    fun pathFileOut(): String{
        return when(isLocalStart()){
            else -> ""
        }
    }

    /**
     * Запуск внешнего преобразования
     * Return True, если что-то пошло не так
     */
    fun execlTraslate(): Boolean{
        val jarname = pathJar()
        if (jarname.isEmpty()) return true
        if (!File(jarname).exists()) {
            println("File JAR " + jarname + " not found")
            return true
        }
        val nameIn = pathFileIn()
        if (nameIn.isEmpty()) return true
        if (!File(nameIn).exists()) {
            println("File In " + nameIn + " not found")
            return true
        }
        val exitVal: Int
        val procBuilder = ProcessBuilder("java", "-jar", jarname, nameIn)
        // перенаправляем стандартный поток ошибок на
        // стандартный вывод
        procBuilder.redirectErrorStream(true)

        // запуск программы
        try {
            val process = procBuilder.start()
            // читаем стандартный поток вывода
            // и выводим на экран
            val stdout = process.getInputStream()
            val isrStdout: InputStreamReader = InputStreamReader(stdout)
            val brStdout = BufferedReader(isrStdout)

            var line: String? = null
            while ((brStdout.readLine().also { line = it }) != null) {
                println(line)
            }

            // ждем пока завершится вызванная программа
            // и сохраняем код, с которым она завершилась в
            // в переменную exitVal
            exitVal = process.waitFor()
        } catch (e: IOException) {
            throw RuntimeException(e)
        } catch (e: InterruptedException) {
            throw RuntimeException(e)
        }
        println("кода завершения работы приложения " + exitVal)

        return false
    }
    /*
            val x0 ="x.txt"
        creatTestFile(x0,12)
        val y0 ="y.txt"
        val  process = Runtime.getRuntime().exec(arrayOf("cp", x0, y0))
        val  result = process.waitFor()
        println(result)
     */
}//object ExitSystemProg