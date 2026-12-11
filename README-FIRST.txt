HACKER MAZE - التشغيل على ويندوز
================================

الطريقة:
1. فك ضغط الفولدر ده في أي مكان تحبه (مثلاً على الديسكتوب).
2. دوس دوبل كليك على: START-HACKERMAZE.bat
3. أول مرة بس: هينزل جافا ومعاها JavaFX (حوالي 300 ميجا) جوه فولدر اسمه jdk
   جنب اللعبة، وبعد كده يبني اللعبة ويفتحها. محتاج نت في أول مرة بس.
   لو النت قطع، شغّل نفس الملف تاني وهو هيكمّل من حيث وقف.
4. بعد كده: نفس الملف يفتح اللعبة على طول، من غير نت.

ملف تاني: RUN-LOGIC-TEST.bat
   بيجرب الداتا ستراكشرز كلها (ستاك، كيو، لينكد ليست، الـundo، دورية الجارد)
   من غير ما يفتح نافذة اللعبة.

اللي محتاجه: ويندوز 10 أو 11 نسخة 64 بت، ومساحة حوالي 1.5 جيجا فاضية.
مفيش أي حاجة بتتسطب على الويندوز: مفيش صلاحيات أدمن ومفيش تغيير في الريجستري.
كل حاجة جوه الفولدر ده. لو مسحت الفولدر، كل حاجة بتتمسح معاه.

لو ظهرت رسالة "Windows protected your PC":
   دوس More info وبعدين Run anyway. السبب إن الملف بينزّل جافا من النت.

لو حصلت أي مشكلة:
   ابعت ملف logs\run.log وفيه كل خطوة حصلت ورسالة الخطأ.

التحكم في اللعبة: الأسهم للحركة، Z أو U للتراجع، R لإعادة اللعب.


HACKER MAZE - running it on Windows (English)
=============================================

1. Extract this folder anywhere you like, for example onto the Desktop.
2. Double-click: START-HACKERMAZE.bat
3. First run only: it downloads Java 21 with JavaFX (about 300 MB) into a
   folder called jdk next to the game, then compiles the game and opens it.
   Internet is needed for that first run only. If the download stops, run
   the same file again and it continues where it stopped.
4. After that, the same file opens the game straight away, offline.

RUN-LOGIC-TEST.bat runs the data structure tests (stack, queue, linked
list, undo, guard patrol, full win route) without opening the game window.

Needs 64-bit Windows 10 or 11 and about 1.5 GB of free disk space.
Nothing is installed on Windows: no admin rights, no registry changes,
everything stays inside this folder. Delete the folder and it is gone.

If Windows shows "Windows protected your PC", click More info and then
Run anyway. That warning appears because the file downloads Java.

If anything goes wrong, send the file logs\run.log. It records every
step and the error message.

Game controls: arrow keys to move, Z or U to undo, R to restart.
