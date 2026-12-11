# شرح مشروع HackerMaze خطوة بخطوة

الملف ده مكتوب لحد لسه بيتعلم جافا. بيشرح المشروع كله من الأول: اللعبة بتعمل إيه، كل كلاس بيعمل إيه، وإزاي ضغطة زر واحدة بتوصل لحد ما تشوف اللاعب بيتحرك على الشاشة.

كل اللي محتاجه عشان تفهم الملف: تعرف أساسيات جافا (كلاسات، متغيرات، لوبس، `if`). مش محتاج تعرف JavaFX قبلها.

---

## 1. اللعبة في كلمتين

إنت لاعب (دايرة سماوي) جوه متاهة. لازم تروح للمفتاح الذهبي الأول، وبعد كده توصل للسيرفر الأخضر. فيه حارس أحمر بيلف في الممر اللي تحت، ولو لمستك بترجع خطوة لورا.

المهم في المشروع مش اللعبة نفسها، المهم إن كل حاجة فيها مبنية بأيدك من غير أي مكتبة جاهزة:

| الحاجة | بتعمل إيه في اللعبة |
|---|---|
| مصفوفة 2D | هي المتاهة نفسها |
| Stack | زرار الرجوع (Undo) |
| Queue | طريق الحارس اللي بيلف عليه |
| Linked List | سجل الحركات والمفاتيح اللي أخدتها |

مفيش `ArrayList` ولا `Stack` ولا `Queue` من مكتبة جافا. الأربعة مكتوبين من الصفر في ملفات `My*.java`.

---

## 2. إزاي تشغّل المشروع

### على ويندوز (أسهل طريقة)

دوس دوبل كليك على `START-HACKERMAZE.bat`. أول مرة بس هينزّل جافا ومعاها JavaFX في فولدر `jdk` جنب المشروع، وبعدها يبني اللعبة ويفتحها. مش محتاج تسطّب أي حاجة.

`RUN-LOGIC-TEST.bat` بيجرب الاختبارات من غير ما يفتح نافذة.

### بإيدك (لو عندك JDK فيه JavaFX)

```bash
javac src/*.java -d out
java -cp out MainApp
```

### اختبار المنطق من غير واجهة

```bash
java -cp out LogicTest
```

لو كل حاجة تمام هيطبع `ALL TESTS PASS`.

### التحكم

- الأسهم: حركة
- `Z` أو `U`: تراجع
- `R`: إعادة من الأول

---

## 3. الملفات ووظيفة كل ملف

| الملف | وظيفته |
|---|---|
| `Maze.java` | المتاهة كجدول أرقام، وأدوات القراءة منه |
| `Position.java` | إحداثيات خلية واحدة (صف وعمود) |
| `MyStack.java` | الستاك: آخر حاجة تدخل أول حاجة تخرج (LIFO) |
| `MyQueue.java` | الطابور: أول حاجة تدخل أول حاجة تخرج (FIFO) |
| `MyLinkedList.java` | لينكد ليست عادية بتضيف في الآخر |
| `Guard.java` | الحارس: مكانه وخط سيره |
| `GameModel.java` | قواعد اللعبة كلها، من غير أي كود واجهة |
| `MainApp.java` | نافذة JavaFX: الرسم والزراير والمؤقت |
| `LogicTest.java` | اختبارات بتشتغل من غير شاشة |

فكرة مهمة: `GameModel` مكتوب بحيث ميعرفش حاجة عن JavaFX خالص. عشان كده تقدر تختبره من غير ما تفتح نافذة، وده اللي `LogicTest` بيعمله.

---

## 4. المتاهة: مصفوفة 2D

في `Maze.java` الخريطة مكتوبة كنص، وكل حرف معناه حاجة:

```java
private static final String[] MAP = {
    "###############",
    "#P....#......K#",
    "#.###.#.#####.#",
    ...
    "#G...........S#",
    "###############",
};
```

- `#` حيطة
- `.` أرضية
- `P` مكان بداية اللاعب
- `K` المفتاح
- `S` السيرفر
- `G` مكان بداية الحارس

الخريطة 11 صف و15 عمود. في الكونستراكتور بنحوّل الحروف لأرقام ونحطها في مصفوفة أرقام:

```java
grid = new int[MAP.length][MAP[0].length()];
// '#' -> WALL (1)   'P' -> START (2)   'S' -> SERVER (3)   'K' -> KEY (4)
// '.' و 'G' -> FLOOR (0)
```

**ليه نحوّلها لأرقام؟** لأن الكود بعد كده بيقارن أرقام بسرعة، ومش محتاج يتعامل مع حروف. الثوابت دي في أول الكلاس:

```java
public static final int FLOOR = 0, WALL = 1, START = 2, SERVER = 3, KEY = 4;
```

الدوال اللي الكلاس بيقدمها:

- `get(row, col)` بترجع رقم الخلية
- `isWall(row, col)` بترجع `true` لو حيطة
- `rows()` و `cols()` أبعاد المتاهة
- `find(type)` بتلف على المصفوفة كلها وترجع أول خلية من النوع المطلوب (بيستخدمها `GameModel` عشان يلاقي مكان البداية)
- `clearKey(row, col)` بتحوّل خلية المفتاح لأرضية بعد ما اللاعب ياخده

**ملاحظة دقيقة:** `G` بتتحول لـ `FLOOR` زي النقطة. يعني مكان الحارس مش متخزن في المتاهة، الحارس ليه مكانه المستقل جوه `Guard`. المتاهة بتعرف الحيطة والأرضية والمفتاح والسيرفر وبس.

---

## 5. Position: خلية واحدة

```java
public class Position {
    public final int row;
    public final int col;
    ...
    public boolean equals(Position other) {
        return other != null && this.row == other.row && this.col == other.col;
    }
}
```

حاجتين تستاهلوا الانتباه:

1. الحقول `final` يعني بعد ما تعمل `new Position(1, 1)` مش هتقدر تغيّرها. لو عايز مكان جديد تعمل كائن جديد.
2. `equals` هنا **مش** الـ `equals` اللي جافا بتعرفه. اللي في جافا اسمه `equals(Object)`, واللي هنا `equals(Position)`: دي نسخة تانية (overload) مش تعديل على الأصلية.

عشان كده الكود بينده عليها بمتغير نوعه `Position` زي `player.equals(guard.position())` وبتشتغل تمام. لكن لو حطيت `Position` جوه `ArrayList` وجربت `contains` ممكن تتفاجئ، لأنها بتنادي النسخة الأصلية.

`toString()` بترجع الشكل `(1, 1)`، وده اللي بتشوفه في البانل على اليمين.

---

## 6. الستاك: زرار الرجوع

الستاك معناها: آخر حاجة دخلت هي أول حاجة تطلع. زي طبق فوق طبق.

التنفيذ في `MyStack.java` بعُقَد (nodes) مش مصفوفة:

```java
private static class Node<T> {
    T data;
    Node<T> next;
}
```

- `push(item)` بتحط العنصر فوق: `top = new Node<>(item, top)`. لاحظ إن العقدة الجديدة بتشاور على الـ `top` القديم، فبقت هي الجديدة.
- `pop()` بتاخد `top.data` وتخلي `top = top.next`.
- `peek()` بتقرا اللي فوق من غير ما تشيله.
- `size()` و `isEmpty()`.
- `snapshot(max)` بترجع لحد `max` عنصر كنصوص، من فوق لتحت. دي اللي البانل بيعرضها.

**إزاي اللعبة بتستخدمه؟** في `GameModel.move()` قبل ما اللاعب يتحرك:

```java
undoStack.push(player);   // احفظ مكاني القديم
player = target;
```

ولما تدوس `Z`:

```java
public boolean undo() {
    if (state == State.WON || undoStack.isEmpty()) return false;
    player = undoStack.pop();
    state = State.PLAYING;
    log("Undo, back to " + player);
    return true;
}
```

فالستاك هنا مش بس بيرجعك خطوة، ده كمان بيرجّعك للحياة لو الحارس مسكك، لأن `state` بترجع `PLAYING` تاني.

---

## 7. الطابور: دورية الحارس

الطابور معناها: أول حاجة دخلت هي أول حاجة تطلع. زي صف عيش.

في `MyQueue.java` بنمسك طرفين:

```java
private Node<T> front;   // أول الطابور
private Node<T> back;    // آخره
```

- `enqueue(item)` بتضيف في الآخر.
- `dequeue()` بتشيل من الأول، ولو الطابور فضى بتخلي `back = null`.
- `snapshot(max)` بترجع من الأول.

**الحارس بيلف إزاي؟** الخطوة الواحدة في `Guard.step()`:

```java
public void step() {
    current = route.dequeue();  // خد أول خطوة من الطابور
    route.enqueue(current);     // رجّعها في آخر الطابور
}
```

يعني الخطوة اللي الحارس واقف عليها بتطلع من الأول وترجع تتزود في الآخر. الطابور بيلف على نفسه، فالحارس بيمشي على نفس المسار للأبد من غير ما تخلص خطواته.

المسار نفسه بيتبني في كونستراكتور `GameModel`:

```java
Position[] patrol = new Position[24];
int i = 0;
for (int c = 2; c <= 13; c++) patrol[i++] = new Position(9, c);   // 12 خطوة يمين
for (int c = 12; c >= 1; c--) patrol[i++] = new Position(9, c);   // 12 خطوة شمال
guard = new Guard(new Position(9, 1), patrol);
```

24 خطوة: من العمود 2 للعمود 13 وبعدين راجع للعمود 1. الحارس بيبدأ واقف في (9, 1).

---

## 8. اللينكد ليست: سجل الحركات

`MyLinkedList.java` ليست عادية بمسكة رأس وذيل:

```java
private Node<T> head;
private Node<T> tail;
```

`addLast(item)` بتضيف في الآخر. ولو الليست فاضية، الرأس والذيل بيبقوا نفس العقدة.

الحاجة اللذيذة هنا في `snapshot(max)`: البانل عايز يعرض **الأحدث الأول**، والليست مخزنة الأقدم الأول. فبدل ما نعكس الليست، بنمشي من الأول ونكتب في المصفوفة من الآخر:

```java
Node<T> cur = head;
int i = size - 1;
while (cur != null) {
    if (i < count) out[i] = cur.data.toString();
    i--;
    cur = cur.next;
}
```

أول عنصر في الليست (الأقدم) بيتكتب في آخر خانة، وآخر عنصر (الأحدث) بيتكتب في `out[0]`. النتيجة: أحدث حاجة فوق في البانل.

**اللعبة بتستخدمه في حاجتين:**

```java
private final MyLinkedList<String> moveLog = new MyLinkedList<>();  // سجل كل حاجة حصلت
private final MyLinkedList<String> keys = new MyLinkedList<>();     // المفاتيح اللي اتاخدت
```

و`hasKey()` سطر واحد:

```java
public boolean hasKey() { return !keys.isEmpty(); }
```

---

## 9. قواعد اللعبة في GameModel

ده أهم ملف في المنطق. فيه الحالة:

```java
public enum State { PLAYING, WON, CAUGHT }
```

وفيه كل حاجة اللعبة بتعرفها: المتاهة، اللاعب، الحارس، الستاك، السجل، المفاتيح.

### الحركة

```java
public boolean move(int dRow, int dCol) {
    if (state != State.PLAYING) return false;              // خلصت اللعبة؟ مفيش حركة

    Position target = new Position(player.row + dRow, player.col + dCol);
    if (maze.isWall(target.row, target.col)) return false; // حيطة؟ قف مكانك

    if (maze.get(target.row, target.col) == Maze.SERVER && !hasKey()) {
        log("Server is locked, find the key first");
        return false;                                       // السيرفر مقفول
    }

    undoStack.push(player);                                 // احفظ المكان القديم
    player = target;                                        // اتحرك
    log("Moved to " + player);

    if (maze.get(player.row, player.col) == Maze.KEY) {     // خدت المفتاح؟
        keys.addLast("Server key");
        maze.clearKey(player.row, player.col);
        log("Picked up the server key");
    }

    if (maze.get(player.row, player.col) == Maze.SERVER) {  // وصلت السيرفر؟
        state = State.WON;
        log("Reached the server, you win");
    } else if (player.equals(guard.position())) {           // الحارس في نفس الخلية؟
        state = State.CAUGHT;
        log("Walked into the guard, caught");
    }
    return true;
}
```

خد بالك من الترتيب في الآخر: **فحص الفوز قبل فحص الإمساك**. ده مقصود. لو اللاعب دخل خلية السيرفر والحارس واقف عليها في نفس اللحظة، الفوز بياخد الأولوية. الـ `LogicTest` بيعتمد على السلوك ده في آخر خطوة.

### الحارس بيتحرك لوحده

```java
public void tickGuard() {
    if (state != State.PLAYING) return;
    guard.step();
    if (guard.position().equals(player)) {   // الحارس دخل على اللاعب
        state = State.CAUGHT;
        log("The guard caught you at " + player);
    }
}
```

### السجل

كل حاجة بتحصل بتتكتب في `moveLog` عن طريق دالة صغيرة:

```java
private void log(String entry) { moveLog.addLast(entry); }
```

عشان كده البانل بيعرض جُمل زي `Moved to (2, 1)` و `Undo, back to (1, 1)`.

### الدوال اللي الواجهة بتقرا منها

`undoStackSnapshot(max)`, `patrolQueueSnapshot(max)`, `moveLogSnapshot(max)` بترجع مصفوفات نصوص جاهزة للعرض، و `undoStackSize()` و `moveLogSize()` و `patrolQueueSize()` للأحجام.

---

## 10. الحارس Guard

كلاس صغير:

- `position()` مكانه الحالي
- `routeLength()` عدد خطوات المسار (24)
- `step()` خطوة واحدة (شفتها فوق)
- `routeSnapshot(max)` الخطوات الجاية للعرض في البانل

الحارس مش بيعرف حاجة عن المتاهة ولا عن اللاعب. هو بس بيلف على طابوره، و`GameModel` هو اللي بيقارن مكانه بمكان اللاعب.

---

## 11. الواجهة: MainApp

هنا كل كود JavaFX. الفكرة العامة: `BorderPane` في النص بتاعه الـ `Canvas` (المتاهة)، وعلى اليمين `VBox` فيه البانل.

### بناء الشاشة

```java
private static final int CELL = 38;   // حجم الخلية بالبكسل

canvas = new Canvas(model.maze().cols() * CELL, model.maze().rows() * CELL);  // 570 × 418
```

يعني 15 عمود × 38 = 570 بكسل عرض، و11 صف × 38 = 418 بكسل طول.

البانل فيه تلات `ListView`:

```java
stackView.setPrefHeight(120);
queueView.setPrefHeight(120);
logView.setPrefHeight(160);
stackView.setFocusTraversable(false);
queueView.setFocusTraversable(false);
logView.setFocusTraversable(false);
```

`setFocusTraversable(false)` دي مهمة وهنشرحها تحت في موضوع الفوكس.

### الرسم

`draw()` بتمشي على كل خلية في المصفوفة وترسمها:

```java
if (cell == Maze.WALL) g.setFill(Color.web("#1f2a44"));   // كحلي غامق
else                   g.setFill(Color.web("#eef2f7"));   // فاتح
g.fillRect(x, y, CELL, CELL);
g.strokeRect(x, y, CELL, CELL);                            // خطوط الشبكة
```

بعد المتاهة بترسم الأشياء فوقها بالترتيب: السيرفر (رمادي لو المفتاح لسه ما اتاخدش، أخضر لو اتاخد)، المفتاح دايرة ذهبية، الحارس دايرة حمراء، وأخيرًا اللاعب دايرة سماوية. اللاعب بيترسم آخر واحد عشان يبقى دايماً فوق الكل.

### تحديث البانل والحالة

```java
private void refresh() {
    draw();
    stackView.getItems().setAll(model.undoStackSnapshot(50));
    queueView.getItems().setAll(model.patrolQueueSnapshot(50));
    logView.getItems().setAll(model.moveLogSnapshot(50));
    // وبعد كده نص الحالة حسب state
}
```

كل مرة يحصل أي حاجة بننده `refresh()`، فهي بترسم من الأول وتاخد نسخة جديدة من التلات ستاكات.

### مؤقت الحارس

```java
timer = new Timeline(new KeyFrame(Duration.millis(650), e -> {
    model.tickGuard();
    refresh();
}));
timer.setCycleCount(Timeline.INDEFINITE);
timer.play();
```

يعني كل 650 مللي ثانية الحارس بياخد خطوة، وبعدها الشاشة بتترسم من جديد. لما اللعبة تخلص (`WON` أو `CAUGHT`) بننده `timer.stop()`، والحارس بيقف.

### لوحة المفاتيح

```java
scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
    KeyCode code = e.getCode();
    if (code == KeyCode.UP)         model.move(-1, 0);
    else if (code == KeyCode.DOWN)  model.move(1, 0);
    else if (code == KeyCode.LEFT)  model.move(0, -1);
    else if (code == KeyCode.RIGHT) model.move(0, 1);
    else if (code == KeyCode.Z || code == KeyCode.U) model.undo();
    else if (code == KeyCode.R) { restart(); e.consume(); return; }
    else return;
    e.consume();
    refresh();
});
```

**ليه `addEventFilter` ومش `setOnKeyPressed`؟** دي حصلت مشكلة حقيقية في المشروع تستاهل تعرفها.

في الأول كان مكتوب `scene.setOnKeyPressed(...)`. المشكلة إن جافا لما النافذة بتفتح بتدي الفوكس لأول عنصر يقبل الفوكس، واللي كان هنا `ListView` بتاع الستاك. والـ `ListView` لما يكون معاه فوكس بياكل الأسهم عشان يحرك اختياره هو، فالحدث مبيوصلش للـ Scene خالص، واللاعب مبيتحركش.

الحل من ناحيتين:

1. `addEventFilter` بيشتغل في مرحلة الالتقاط، يعني قبل ما العنصر اللي معاه الفوكس يشوف الحدث. فاللعبة بتاخد الأسهم مهما كان مين معاه الفوكس.
2. `setFocusTraversable(false)` على التلات ليستات، فمش بتاخد فوكس من الأول.
3. وكمان `canvas.requestFocus()` بعد `stage.show()` عشان الفوكس يبدأ على المتاهة.

و`e.consume()` في الآخر معناها: الحدث خلص هنا، متكملوش لحد تاني.

---

## 12. رحلة ضغطة زر: من الزر للرسم

خد معاك الخطوات دي على حركة واحدة: اللاعب واقف في (1, 1) وداس سهم تحت.

1. **جافا تستقبل الزر.** الـ Scene بيلتقط `KEY_PRESSED`، والكود بيشوف `KeyCode.DOWN`.
2. **بينده على الموديل.** `model.move(1, 0)` يعني: صف + 1، عمود + 0.
3. **الموديل بيتأكد الأول.** اللعبة شغالة؟ آه. الخلية اللي تحت `(2, 1)` حيطة؟ لأ. سيرفر ومفيش مفتاح؟ لأ.
4. **بيحفظ المكان القديم.** `undoStack.push(player)` بتحط `(1, 1)` فوق الستاك.
5. **بيحرك اللاعب.** `player = target` بقت `(2, 1)`.
6. **بيكتب في السجل.** `moveLog.addLast("Moved to (2, 1)")`.
7. **بيشوف في حاجة حصلت؟** الخلية فيها مفتاح؟ لأ. سيرفر؟ لأ. الحارس واقف عليها؟ لأ.
8. **بيرجع للواجهة.** بعد `move` الواجهة بتنده `refresh()`.
9. **`refresh()` بترسم من جديد.** `draw()` بتمسح وترسم الـ 165 خلية، وتحط السيرفر والمفتاح والحارس، وتختم باللاعب في مكانه الجديد.
10. **وبتحدّث البانل.** الستاك بقى فيه `(1, 1)` فوق، والسجل فيه سطر جديد فوق.

كل ده بيحصل في أقل من جزء من الثانية، وعشان كده بتحس إن اللعبة بتستجيب فورًا.

وفي نفس الوقت، في الخلفية، كل 650 مللي ثانية: المؤقت بينده `tickGuard()` → الحارس بياخد خطوة من أول الطابور ويحطها في آخره → لو بقى في نفس خلية اللاعب، الحالة بتبقى `CAUGHT` → `refresh()` بترسم وبتغيّر نص الحالة لرسالة الإمساك.

---

## 13. المفاهيم البرمجية اللي المشروع بيستخدمها

المشروع صغير، بس جواه معظم الأفكار الأساسية اللي هتحتاجها في أي برنامج كبير. كل فكرة هنا مربوطة بمكانها في الكود، مش كلام عام.

### الكلاسات والكائنات

الكلاس هو التصميم، والكائن هو النسخة الشغالة منه. `Position` تصميم، و `new Position(9, 1)` كائن واحد بعينه.

المشروع فيه كذا كائن شغال في نفس الوقت:

- `GameModel` بيعمل كائن `Maze` واحد، وكائن `Guard` واحد، وكائن `Position` للاعب.
- كل عقدة في الستاك والطابور واللينكد ليست هي كائن `Node` لوحده، ومربوطة باللي بعدها.
- `MainApp` بيعمل كائن `GameModel` واحد بس، وكل الشاشة بتقرا منه.

لما تعمل `restart()` بيتبني `GameModel` جديد من الأول، وكل الكائنات القديمة بتتشال مع بعض. ده مثال إن الكائن بيعيش لحد ما مبقاش حد محتاجه.

### التغليف (encapsulation)

الفكرة: الكلاس يخبي بياناته جواه ويطلّع للناس دوال واضحة بس. في الكود ده الحقول كلها `private`:

```java
private Node<T> top;        // في MyStack: محدش برة يقدر يلعب في الستاك من غير push و pop
private int size;

private final int[][] grid; // في Maze: المتاهة نفسها مقفولة
```

`GameModel` نفسه بيمسك الستاك والسجل:

```java
private final MyStack<Position> undoStack = new MyStack<>();
private final MyLinkedList<String> moveLog = new MyLinkedList<>();
```

`MainApp` مش قادر ياخد `undoStack` ويعمل عليه `pop` بنفسه. اللي متاح له دوال بس: `undoStackSnapshot(50)` للعرض، و `undo()` للتراجع. يعني الواجهة بتقرا وما بتعدلش.

الفايدة العملية: لو بكرة قررت تغيّر الستاك من عُقَد لمصفوفة، هتعدّل ملف `MyStack` لوحده، وأي كود بيستخدمه هيفضل شغال زي ما هو.

فيه استثناء مقصود: في `Position` الحقلين `public final`. الكلاس صغير جدًا ومش بيحمي أي حاجة، فالتغليف هنا كان هيبقى مضايقة أكتر من فايدة.

### الجنيريكس (generics)

التلات ستاكات مكتوبين بنوع مفتوح `<T>`:

```java
public class MyStack<T> { ... }
public class MyQueue<T> { ... }
public class MyLinkedList<T> { ... }
```

يعني كتبت الكلاس مرة واحدة، وبيشتغل مع أي نوع. وفي الاستخدام بتحدد النوع:

```java
MyStack<Position> undoStack = new MyStack<>();   // ستاك إحداثيات
MyLinkedList<String> moveLog = new MyLinkedList<>();  // ليست نصوص
```

والفايدة إن الكومبايلر بيتأكد منك: `undoStack.pop()` بترجع `Position` على طول من غير `cast`. ولو حاولت تحط `String` في ستاك `Position` الكود مش هيكومبايل أصلاً.

نفس الكلاس بيستخدم بأنواع مختلفة في المشروع: `GameModel` بيستخدم `MyStack<Position>` و `MyLinkedList<String>`، و`LogicTest` بيستخدم `MyStack<String>` و `MyQueue<Integer>`. الكود واحد.

وفي `Node` جوّه كل كلاس بنكتب `new Node<>(item, top)` بالـ `<>` الفاضية، والكومبايلر يفهم النوع من السياق.

### فصل الموديل عن الواجهة

ده أهم قرار تصميمي في المشروع. `GameModel` مش عارف حاجة عن الشاشة: مفيش عنده ألوان ولا بكسل ولا `Canvas`. أبسط دليل إن الملفات اللي فيها المنطق (`Maze`, `Position`, `MyStack`, `MyQueue`, `MyLinkedList`, `Guard`, `GameModel`) مفيهاش ولا سطر `import` واحد.

والواجهة في الاتجاه التاني: `MainApp` بينده على دوال الموديل، وبعدين بياخد منه نسخ للعرض. هو بيحرّك اللاعب، بس مش هو اللي بيقرر لو الحركة مسموحة ولا لأ.

الفايدة ظهرت في حاجة عملية: `LogicTest` بيشتغل على نفس الموديل من غير شاشة خالص، عشان كده تقدر تختبر اللعبة على سيرفر من غير شاشة.

### التعامل مع الأحداث وحلقة اللعبة

المشروع فيه حلقتين شغالين مع بعض:

**حلقة بالحدث (event-driven):** مفيش لوب بتلف. الكود بيستنى، ولما يحصل حدث (ضغطة زر) بيتنفذ:

```java
scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> { ... model.move(...); refresh(); });
```

**حلقة بالوقت (time-driven):** المؤقت بينده كل 650 مللي:

```java
new Timeline(new KeyFrame(Duration.millis(650), e -> { model.tickGuard(); refresh(); }))
```

ده اللي بيخلي الحارس يتحرك لوحده وإنت واقف مش بتعمل حاجة. في الألعاب القديمة كان ده `while(true)` جوه اللوب الرئيسي، وهنا JavaFX هي اللي بتدير التوقيت.

نقطة مهمة: كل الكود ده بيشتغل على thread واحد، اسمه FX Application Thread. مفيش threads تانية في المشروع، فمفيش أي مشاكل تزامن، و`refresh()` آمنة إنها تنده من أي مكان هنا.

### الثوابت والـ enum

فيه أسلوبين مستخدمين في المشروع، وكل واحد في مكانه:

**ثوابت رقمية** للمتاهة:

```java
public static final int FLOOR = 0, WALL = 1, START = 2, SERVER = 3, KEY = 4;
```

بدل ما تكتب `if (cell == 1)` في كل مكان، بتكتب `if (cell == Maze.WALL)`. الرقم نفسه مش مهم، الاسم هو اللي بيشرح.

**enum** لحالة اللعبة:

```java
public enum State { PLAYING, WON, CAUGHT }
```

الحالة هنا واحدة من تلاتة وبس، فمفيش معنى إنها تبقى رقم. ولو حاولت تكتب `State.FINISHED` الكومبايلر هيرفض على طول، وده أرحم من غلطة بتظهر وإنت بتلعب.

### التعامل مع الحدود (bounds)

دي نقطة تستاهل وقفة، لأن فيها قرار تصميم مش باين.

`Maze.get(row, col)` مفيهاش أي تشييك على الحدود:

```java
public int get(int row, int col) { return grid[row][col]; }
```

لو نادتها بصف 99 هتضرب `ArrayIndexOutOfBoundsException`. إزاي مبيحصلش ده؟ لأن الخريطة نفسها محاطة بحيطة من كل ناحية:

```
###############
#P....#......K#
...
###############
```

واللاعب مش بيتحرك غير بعد `isWall`، فهو عمره ما يطلع برة الشبكة. يعني الحماية موجودة، بس في التصميم مش في الكود.

نفس الافتراض موجود في `LogicTest.walkTo`، اللي بيلف على الجيران من غير تشييك حدود، ومعتمد على نفس الحيطة.

عشان كده لو عدّلت الخريطة وشلت الحيطة من الحرف، اللعبة هتقع. أول حاجة تتأكد منها بعد أي تعديل في `MAP` إن كل صف بنفس الطول وإن الحواف كلها `#`.

وفي أماكن تانية الحماية مكتوبة صريح:

- `snapshot(max)` بياخد `Math.min(size, max)`، فمهما طلبت أكتر من اللي موجود بيرجع اللي موجود بس.
- `Position.equals` بيتأكد `other != null` الأول.
- `pop()` و `dequeue()` مكتوب في الكومنت بتاعهم إن اللي بينده لازم يتأكد إن الستاك مش فاضي. ده شرط على اللي بيستخدم الدالة (precondition)، ومش متشييك جواها.

### إزاي الأجزاء بتتكلم مع بعض

```
MainApp  ──ينده──>  GameModel  ──بينده──>  Maze
   │                    │                Guard  ──بينده──>  MyQueue
   │                    ├──────────────> MyStack
   │                    └──────────────> MyLinkedList
   │
   └──يقرا منه──>  snapshots (مصفوفات نصوص جاهزة للعرض)

LogicTest  ──ينده──>  GameModel   (من غير أي واجهة)
```

القاعدة: كل حاجة بتحصل في اللعبة بتمر من `GameModel`. الواجهة مش بتلمس `Guard` ولا `Maze` مباشرة، و`Guard` مش عارف حاجة عن اللاعب. كل كلاس بيعمل شغله وبس، واللي بينسّق بينهم هو `GameModel`.

### الوراثة والتركيب

المشروع بيستخدم **التركيب** (composition) في كل حاجة تقريبًا: `GameModel` عنده `Maze`، عنده `Guard`، عنده `MyStack`. يعني علاقة "عنده" (has-a).

الوراثة (inheritance) مستخدمة في مكان واحد بس:

```java
public class MainApp extends Application { ... }
```

وده إجباري من JavaFX عشان البرنامج يبقى تطبيق سطح مكتب. علاقة "هو" (is-a).

القاعدة اللي تستفيد منها: استخدم التركيب لما تحب تجمع حاجات مع بعض، والوراثة لما تحتاج تورّث سلوك إطار عمل بيطلب منك كده.

## 14. الاختبار: LogicTest

`LogicTest` بيشتغل من غير شاشة خالص، وبيتأكد من المنطق:

| الاختبار | بيتأكد من إيه |
|---|---|
| `testStructures` | الستاك LIFO، الطابور FIFO، واللينكد ليست بترجع الأحدث الأول |
| `testQueueCycles` | بعد دورة كاملة (24 خطوة) الحارس رجع لمكانه الأول |
| `testUndo` | حركة واحدة + تراجع = رجوع لمكان البداية |
| `testCaught` | النزول على خلية الحارس = إمساك، والتراجع بيرجّع اللعب تاني |
| `testFullWin` | مسار كامل: مفتاح → ممر الحارس → سيرفر = فوز |

فيه دالة مساعدة اسمها `walkTo` بتلاقي أقصر طريق بين خليتين بـ BFS (بحث بالعرض) وتمشي عليه. دي أداة للاختبار بس، مش جزء من اللعبة.

`check(condition, name)` بتطبع `ok: ...` لو صح، ولو غلط بتطبع `FAIL: ...` وتوقف البرنامج بكود خطأ.

---

## 15. حاجات تجربها بنفسك

1. غيّر الخريطة في `Maze.java`: زوّد صف أو وسّع المتاهة. اتأكد إن كل الصفوف بنفس الطول، وإن فيه `P` و`K` و`S` واحد من كل نوع.
2. غيّر سرعة الحارس: رقم `650` في `MainApp` صغّره يبقى أسرع، كبّره يبقى أبطأ.
3. خلّي الحارس يمشي على مسار تاني: عدّل اللوب اللي بيبني `patrol` في `GameModel`.
4. جرّب تعمل زرار Redo: ده محتاج ستاك تاني، كل تراجع يحط المكان اللي سيبته فيه.
5. زوّد عدّاد حركات في البانل: عندك `moveLogSize()` جاهزة.

أي تعديل تعمله، شغّل `LogicTest` الأول. لو لسه بيطبع `ALL TESTS PASS` يبقى مكسرتش حاجة في المنطق.
