# Lab 11: Mutation testing, PIT-ээр тестийн чанараа хэмжих

- Оюутан: О.Сайнзаяа
- Оюутны код: B252270209

## Орчин

java -version:

    openjdk version "25.0.2" 2026-01-20 LTS
    OpenJDK Runtime Environment Temurin-25.0.2+10 (build 25.0.2+10-LTS)
    OpenJDK 64-Bit Server VM Temurin-25.0.2+10 (build 25.0.2+10-LTS, mixed mode, sharing)

mvn -version:

    Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
    Maven home: /Users/tselmuunzaya/tools/apache-maven-3.9.9
    Java version: 25.0.2, vendor: Eclipse Adoptium, runtime: /Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home
    Default locale: en_MN, platform encoding: UTF-8
    OS name: "mac os x", version: "26.5.2", arch: "aarch64", family: "mac"

## Эхний хэмжилт (Starter, src/main ба тест өөрчлөгдөөгүй)

| Хэрэгсэл | Үр дүн | Нотолгоо |
|---|---|---|
| JaCoCo | Line 25/25 (100%), Branch 38/41 (92%) | results/jacoco-start.csv, results/mvn-verify-start.txt |
| PIT | Generated 63 mutations, Killed 17 (27%), Test strength 27%, SURVIVED 46 | results/pit-start.txt, results/pit-start-mutations.csv, results/pit-start-mutations.xml, results/pit-start-survivors.txt |

![JaCoCo start](screenshots/jacoco-start.png)

Ажиглалт: JaCoCo Line 100% гэж харуулж байхад PIT-ийн mutation coverage ердөө 27% байна. JaCoCo нь мөр, салаа ажилласан эсэхийг л хэмждэг, харин кодыг өөрчлөхөд тест унадаг эсэхийг хэмждэггүй. Starter-ийн тестүүд зөвхөн assertNotNull, муж шалгадаг тул кодыг эвдэхэд ихэнхдээ өнгөрч байна: 63 мутантын 46 нь амьд үлдсэн.

## A: Амьд мутантуудын ангилал

Бүх 46 амьд мутант results/pit-start-survivors.txt-д байгаа. Нийт 46 = letterGrade 19 + gpa 4 + scholarship 23. Equivalent гэж ангилсан мутант байхгүй, бүгд бодит зан төлөвийг өөрчилдөг тул тест дутуу.

| Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл ба арга хэмжээ |
|---|---|---|---|---|
| 20 | changed conditional boundary (score < 0 -> <= 0, score > 100 -> >= 100) | 2 | Тест дутуу | 0 ба 100 нь хүчинтэй оролт, мутантад exception шидэх тул үр дүн өөрчлөгдөнө. letterGrade(0) = F, letterGrade(100) = A |
| 23-26 | changed conditional boundary (>= 90, 80, 70, 60 -> >) | 4 | Тест дутуу | Заагийн оноо дээр дүн өөрчлөгдөнө. 90 -> A, 80 -> B, 70 -> C, 60 -> D тест |
| 23-26 | removed conditional, replaced comparison check with true / false | 8 | Тест дутуу | Салаа үргэлж эсвэл хэзээ ч ажиллахад буцах дүн өөр болно, assertNotNull ялгахгүй. Дүн бүрийг яг assertEquals |
| 23-27 | replaced return value with "" | 5 | Тест дутуу | "" нь null биш тул assertNotNull өнгөрнө. A, B, C, D, F-ийг яг утгаар шалгана |
| 36 | Changed switch default to be first case | 1 | Тест дутуу | F дүн default-д орох ёстой, мутантад default-ийн зам өөрчлөгдөнө. gpa({40}) = 0.0 |
| 38 | Replaced double addition with subtraction (case B) | 1 | Тест дутуу | Үр дүн муж 0-4 дотор үлддэг тул муж шалгалт барихгүй. gpa({85}) = 3.0 |
| 40 | Replaced double addition with subtraction (case D) | 1 | Тест дутуу | Мөн муж дотор үлдэнэ. gpa({65}) = 1.0 |
| 44 | replaced double return with 0.0d | 1 | Тест дутуу | 0.0 нь 0-4 мужид орно. Голчийг яг утгаар шалгана |
| 48 | changed conditional boundary (gpa < 0 -> <= 0, credits < 0 -> <= 0) | 2 | Тест дутуу | gpa = 0 ба credits = 0 нь хүчинтэй оролт, мутантад exception шидэгдэнэ |
| 48 | removed conditional, replaced comparison check with true | 1 | Тест дутуу | Сөрөг голчийн шалгалт тестлэгдээгүй. gpa = -0.1 -> IllegalArgumentException |
| 51 | removed conditional, replaced equality check with true / false | 2 | Тест дутуу | hasViolation нь үр дүнг 0 болгох ёстой, одоогийн тест муж л шалгадаг. Зөрчилтэй ба зөрчилгүй хоёр дээр яг утга |
| 52 | boundary 2, conditional true / false 4, replaced int return with 0 1 | 7 | Тест дутуу | gpa >= 3.8 ба credits >= 15 нөхцөл тус бүр үр дүнг өөрчилнө. 3.8/15, 3.79/15, 3.8/14 -> яг 100 ба бусад |
| 53 | boundary 2, conditional true / false 4, replaced int return with 0 1 | 7 | Тест дутуу | gpa >= 3.4 ба credits >= 12. 3.4/12, 3.39/12, 3.4/11 -> яг 70 |
| 54 | boundary 1, conditional true / false 2, replaced int return with 0 1 | 4 | Тест дутуу | gpa >= 3.0 дээр 50. 3.0 ба 2.99 -> яг 50 ба 0 |

Нийлбэр: 2 + 4 + 8 + 5 + 1 + 1 + 1 + 1 + 2 + 1 + 2 + 7 + 7 + 4 = 46.

## B: Тестүүдийг хүчтэй болгох

| Хэмжилт | Commit | Killed | Test strength | Нотолгоо |
|---|---|---|---|---|
| Эхлэл (Starter) | Add initial JaCoCo and PIT measurements | 17/63 (27%) | 27% | results/pit-start.txt |
| B1: assertion-ууд яг утгатай | B1: replace weak assertions ... | 45/63 (71%) | 71% | results/pit-B1.txt |
| B2: зааг утгын тестүүд | B2: add boundary-value tests ... | 63/63 (100%) | 100% | results/pit-B2.txt |

**B1.** assertNotNull ба муж шалгах assertTrue-г яг утгын assertEquals болгосон (letterGrade 95/85/75/65/30 -> A/B/C/D/F, gpa 3.5/1.5/0.0, scholarship 100/70/50/0/0). Үр дүнд 46 амьд мутантаас 28 нь баригдаж, 18 үлдсэн (results/pit-B1-survivors.txt): бүгд заагийн утга, тухайлбал 13 `changed conditional boundary` ба 5 `replaced comparison check with true`.

**B2.** Үлдсэн 18 мутантыг заагийн утгын тестээр барьсан: letterGrade-д 100, 90, 89.99, 80, 79.99, 70, 69.99, 60, 59.99, 0 ба 100.01, -0.01 (exception); gpa-д A, B, C, D, F бүх үсгэн дүн тус тусдаа; scholarship-д 3.8/15, 3.79/15, 3.8/14, 3.4/12, 3.39/12, 3.4/11, 3.0/0, 2.99/20, 4.0/15, 0.0/0, зөрчилтэй 3.8/15 ба gpa = -0.1 (exception). Үр дүн: 63/63 амьд мутантгүй.

![PIT final](screenshots/pit-B2.png)

Эцсийн тестийн багц: 28 тест ногоон (results/mvn-test-B2.txt). Equivalent гэж хассан мутант байхгүй, Mutation Coverage 100% (зорилт ≥ 85%).

## C: Гараар мутант (PIT-гүйгээр)

**C1: gpa >= 3.8 -> gpa > 3.8.** scholarship()-ийн мөр 52 дээр гараар өөрчилж `mvn test` ажиллуулсан (results/mvn-test-manual-mutant.txt). Унасан тест: `ScholarshipCalculatorTest.scholarship_boundaries(double, int, boolean, int)[1]` буюу (gpa 3.8, credits 15, зөрчилгүй), алдаа: `expected: <100> but was: <70>`. Нийт 28 тестээс 1 нь унав, B2-ийн заагийн тест мутантыг барьсан. Дараа нь `git checkout -- src/main`-ээр буцаасан, мутацитай код commit хийгдээгүй.

**C2: өөрийн equivalent мутант.** gpa() дахь `default: break;` мөрийг устгасан (results/mvn-test-equivalent-mutant.txt): 28 тест бүгд ногоон хэвээр. Default салаа зөвхөн `break` хийдэг, ямар ч утга өөрчилдөггүй тул F дүн нь устгасны дараа ч switch-ээс нэмэлтгүй гарна. Бүх оролтод зан төлөв ижил тул ямар ч тест энэ мутантыг барих боломжгүй, тиймээс equivalent. Үүнийг мөн буцаасан (`git checkout -- src/main`).

## Дахин ажиллуулах

    mvn clean verify 2>&1 | tee results/mvn-verify-start.txt
    mvn test-compile org.pitest:pitest-maven:mutationCoverage 2>&1 | tee results/pit-B2.txt

## Дүгнэлт

JaCoCo-ийн Line 100% нь мөр бүр ажилласан гэсэн үг боловч тест түүнийг зөв эсэхийг шалгасан эсэхийг хэлдэггүй, харин PIT нь кодыг зориудаар эвдэж тест унаж байгаа эсэхийг хэмждэг. Starter дээр Line 25/25 (100%), Branch 38/41 байхад mutation coverage ердөө 27% (17/63) байсан нь тестүүд assertNotNull, муж шалгалтаар л хязгаарлагдаж байсныг харуулна. Assertion-уудыг яг утгатай болгоход 71% (45/63), зааг утгын тест нэмэхэд 100% (63/63) болсон. Заагийн алдаа (>= ба >) нь хамралтаар огт харагдахгүй, зөвхөн яг заагийн утгаар шалгахад л илэрдэг. Гар мутант `gpa > 3.8` ба equivalent мутант `default: break;`-ийг туршиж, бодит зан төлөвийг өөрчилдөг ба өөрчилдөггүй өөрчлөлтийн ялгааг ойлгосон. AI-гаар тест бичүүлбэл assertNotNull, муж шалгах зэрэг сул assertion бичих эсвэл нэг л утгыг шалгаад хамралтыг л хангах хандлагатай, тэгээд Line Coverage өндөр харагдуулж чаддаг. Иймээс AI-ийн тестийг зөвхөн хамралтаар биш, mutation score-оор шалгаж, амьд мутантуудыг дахин тестээр барих хэрэгтэй.