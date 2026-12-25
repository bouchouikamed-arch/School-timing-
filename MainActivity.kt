package dz.school.timing

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SchoolClass(val name:String,val level:String,val stream:String)
data class Teacher(val name:String,val subject:String,val levels:Set<String>)
data class Lesson(val section:String,val subject:String,val teacher:String,val hours:Int,val type:String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PDFBoxResourceLoader.init(applicationContext)
        setContent { MaterialTheme { SchoolApp() } }
    }
}

@Composable
fun SchoolApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val classes = remember { mutableStateListOf<SchoolClass>() }
    val teachers = remember { mutableStateListOf<Teacher>() }
    val lessons = remember { mutableStateListOf<Lesson>() }
    var section by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("الأولى") }
    var stream by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var teacherSubject by remember { mutableStateOf("") }
    var teacherLevels by remember { mutableStateOf("الأولى،الثانية") }
    var lessonSection by remember { mutableStateOf("") }
    var lessonSubject by remember { mutableStateOf("") }
    var lessonTeacher by remember { mutableStateOf("") }
    var lessonHours by remember { mutableStateOf("2") }
    var pdfText by remember { mutableStateOf("لم يتم استيراد ملف بعد.") }
    var output by remember { mutableStateOf("أضف الأقسام والأساتذة والحصص ثم اطلب فحص التوقيت.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            pdfText = "جارٍ قراءة ملف PDF..."
            try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    val doc = PDDocument.load(input)
                    val extracted = PDFTextStripper().getText(doc)
                    doc.close()
                    extracted
                } ?: "تعذرت قراءة الملف."
                pdfText = if (text.isBlank()) "لم يُستخرج نص. قد يكون PDF عبارة عن صور ممسوحة ضوئياً ويحتاج OCR." else text
            } catch (e: Exception) { pdfText = "تعذر قراءة PDF: ${e.message}" }
        }
    }

    Scaffold(topBar = { TopAppBarCompat() }) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("إدارة الخريطة التربوية", style=MaterialTheme.typography.titleLarge)
                Text("نسخة تأسيسية Android. البيانات في هذه النسخة تبقى أثناء فتح التطبيق؛ الحفظ الدائم والتوليد الكامل قيد التطوير.", style=MaterialTheme.typography.bodySmall)
            }
            item {
                Card { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("1) استيراد الخريطة PDF", style=MaterialTheme.typography.titleMedium)
                    Button(onClick={ picker.launch(arrayOf("application/pdf")) }) { Text("اختيار ملف PDF") }
                    Text(pdfText.take(1800), style=MaterialTheme.typography.bodySmall)
                } }
            }
            item {
                Card { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("2) الأقسام والأفواج", style=MaterialTheme.typography.titleMedium)
                    OutlinedTextField(section,{section=it},label={Text("اسم القسم")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(stream,{stream=it},label={Text("الشعبة")},modifier=Modifier.fillMaxWidth())
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        listOf("الأولى","الثانية","الثالثة").forEach { v -> FilterChip(selected=level==v,onClick={level=v},label={Text(v)}) }
                    }
                    Button(onClick={ if(section.isNotBlank()) { classes.add(SchoolClass(section,level,stream)); section=""; stream="" } }) { Text("إضافة القسم") }
                    classes.forEach { Text("• ${it.name} — ${it.level} ${it.stream}") }
                } }
            }
            item {
                Card { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("3) الأساتذة", style=MaterialTheme.typography.titleMedium)
                    OutlinedTextField(teacherName,{teacherName=it},label={Text("اسم الأستاذ")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(teacherSubject,{teacherSubject=it},label={Text("المادة")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(teacherLevels,{teacherLevels=it},label={Text("مستويان فقط: الأولى،الثانية")},modifier=Modifier.fillMaxWidth())
                    Button(onClick={
                        val ls=teacherLevels.split("،",",").map{it.trim()}.filter{it in listOf("الأولى","الثانية","الثالثة")}.toSet()
                        if(teacherName.isNotBlank() && teacherSubject.isNotBlank() && ls.size==2) { teachers.add(Teacher(teacherName,teacherSubject,ls)); teacherName="";teacherSubject="" }
                    }) { Text("إضافة الأستاذ") }
                    teachers.forEach { Text("• ${it.name} — ${it.subject} — ${it.levels.joinToString(" + ")}") }
                } }
            }
            item {
                Card { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("4) الحصص الأسبوعية", style=MaterialTheme.typography.titleMedium)
                    OutlinedTextField(lessonSection,{lessonSection=it},label={Text("اسم القسم كما أُدخل")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(lessonSubject,{lessonSubject=it},label={Text("المادة")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(lessonTeacher,{lessonTeacher=it},label={Text("اسم الأستاذ كما أُدخل")},modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(lessonHours,{lessonHours=it},label={Text("عدد الساعات")},modifier=Modifier.fillMaxWidth())
                    Button(onClick={
                        val h=lessonHours.toIntOrNull() ?: 0
                        val c=classes.find{it.name==lessonSection}; val t=teachers.find{it.name==lessonTeacher}
                        if(c!=null && t!=null && lessonSubject.isNotBlank() && h in 1..20 && t.subject.equals(lessonSubject,true) && c.level in t.levels) {
                            lessons.add(Lesson(lessonSection,lessonSubject,lessonTeacher,h,"عادية"))
                            lessonSubject=""; lessonHours="2"
                        } else output="لم تُضف الحصة: تحقق من القسم والأستاذ والمادة والمستوى والساعات."
                    }) { Text("إضافة الحصة") }
                    lessons.forEach { Text("• ${it.section}: ${it.subject} — ${it.teacher} — ${it.hours} س") }
                } }
            }
            item {
                Card { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("5) فحص أولي للقيود", style=MaterialTheme.typography.titleMedium)
                    Button(onClick={
                        val errors=mutableListOf<String>()
                        lessons.groupBy{it.section}.forEach{(s,ls)-> if(ls.sumOf{it.hours}>36) errors.add("$s يتجاوز 36 ساعة")}
                        lessons.groupBy{it.teacher}.forEach{(t,ls)-> if(ls.sumOf{it.hours}>20) errors.add("$t يتجاوز 20 ساعة")}
                        if(errors.isEmpty()) output="الفحص الأولي: لم يُكتشف تجاوز لسقف 36 ساعة للقسم أو 20 ساعة للأستاذ. هذا ليس جدولاً زمنياً بعد ولا يثبت غياب التعارضات الزمنية."
                        else output=errors.joinToString("\n")
                    }) { Text("فحص الأحجام الساعية") }
                    Text(output)
                } }
            }
            item { Text("التطوير التالي: محرك جدولة زمني كامل، موارد المخابر والملاعب، توزيع TP/TD بالتبادل، حفظ دائم، وتصدير الجداول.", style=MaterialTheme.typography.bodySmall) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarCompat() {
    TopAppBar(title={ Text("التوقيت المدرسي الذكي – الجزائر") })
}
