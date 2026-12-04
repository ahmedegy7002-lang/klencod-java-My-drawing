package apps.worldofevolution;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.content.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.*;

import java.io.*;
import java.util.*;

public class MainActivity extends Activity {

    private static final int BG = 0xFF0D1117;
    private static final int SURFACE = 0xFF161B22;
    private static final int ALT = 0xFF21262D;
    private static final int TEXT = 0xFFE6EDF3;
    private static final int MUTED = 0xFF8B949E;

    private DrawingView drawing;

    private int currentColor = Color.RED;
    private float brushSize = 10f;
    private int opacity = 255;

    private String currentTool = "PEN";

    private final ArrayList<Integer> colors = new ArrayList<>();

    private TextView toolStatus;

    private int dp(float v) {
        return (int)(v * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        colors.add(Color.WHITE);
        colors.add(Color.BLACK);
        colors.add(Color.RED);
        colors.add(Color.GREEN);
        colors.add(Color.BLUE);
        colors.add(Color.YELLOW);
        colors.add(Color.CYAN);
        colors.add(Color.MAGENTA);
        colors.add(0xFFFF9800);
        colors.add(0xFF795548);
        colors.add(0xFF9C27B0);
        colors.add(0xFF00BCD4);

        buildInterface();
    }

    private void buildInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(10), dp(8), dp(10), dp(8));
        header.setBackgroundColor(SURFACE);

        TextView title = new TextView(this);
        title.setText("ART STUDIO");
        title.setTextColor(TEXT);
        title.setTextSize(18);
        title.setTypeface(null, 1);

        header.addView(title,
                new LinearLayout.LayoutParams(0, -2, 1));

        Button undo = button("↶");
        undo.setOnClickListener(v -> drawing.undo());
        header.addView(undo);

        Button redo = button("↷");
        redo.setOnClickListener(v -> drawing.redo());
        header.addView(redo);

        Button delete = button("حذف المحدد");
        delete.setOnClickListener(v -> drawing.deleteSelected());
        header.addView(delete);

        Button save = button("💾");
        save.setOnClickListener(v -> saveImage());
        header.addView(save);

        root.addView(header);

        toolStatus = new TextView(this);
        toolStatus.setText("الأداة الحالية: القلم");
        toolStatus.setTextColor(TEXT);
        toolStatus.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.addView(toolStatus);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.WHITE);

        drawing = new DrawingView(this);

        frame.addView(drawing,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout.LayoutParams fp =
                new LinearLayout.LayoutParams(-1, 0, 1);

        fp.setMargins(dp(8), dp(4), dp(8), dp(8));

        root.addView(frame, fp);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.VERTICAL);
        tools.setPadding(dp(8), dp(8), dp(8), dp(8));
        tools.setBackgroundColor(SURFACE);

        tools.addView(label("أدوات الرسم والتحديد"));

        HorizontalScrollView toolScroll =
                new HorizontalScrollView(this);

        LinearLayout toolRow = new LinearLayout(this);

        addTool(toolRow, "✋ تحديد", "SELECT");
        addTool(toolRow, "✏️ قلم", "PEN");
        addTool(toolRow, "🧽 ممحاة", "ERASER");
        addTool(toolRow, "📏 خط", "LINE");
        addTool(toolRow, "▭ مستطيل", "RECT");
        addTool(toolRow, "◯ دائرة", "CIRCLE");
        addTool(toolRow, "➤ سهم", "ARROW");

        toolScroll.addView(toolRow);
        tools.addView(toolScroll);

        tools.addView(label("الألوان"));

        HorizontalScrollView colorScroll =
                new HorizontalScrollView(this);

        LinearLayout colorRow = new LinearLayout(this);

        for (int color : colors) {

            Button b = new Button(this);

            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(color);
            shape.setStroke(dp(2), 0xFF777777);

            b.setBackground(shape);
            b.setText("");

            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(dp(42), dp(42));

            p.setMargins(dp(4), dp(4), dp(4), dp(4));

            colorRow.addView(b, p);

            b.setOnClickListener(v -> {
                currentColor = color;
                drawing.setColor(color);
            });
        }

        colorScroll.addView(colorRow);
        tools.addView(colorScroll);

        Button customColor = button("اختيار لون مخصص");
        customColor.setOnClickListener(v -> chooseColor());
        tools.addView(customColor);

        tools.addView(label("حجم الفرشاة"));

        SeekBar sizeSeek = new SeekBar(this);
        sizeSeek.setMax(100);
        sizeSeek.setProgress(10);
        tools.addView(sizeSeek);

        sizeSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            public void onProgressChanged(
                    SeekBar s, int progress, boolean user) {

                brushSize = Math.max(1, progress);
                drawing.setBrushSize(brushSize);
            }

            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        tools.addView(label("شفافية الرسم"));

        SeekBar alphaSeek = new SeekBar(this);
        alphaSeek.setMax(255);
        alphaSeek.setProgress(255);
        tools.addView(alphaSeek);

        alphaSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            public void onProgressChanged(
                    SeekBar s, int progress, boolean user) {

                opacity = progress;
                drawing.setOpacity(progress);
            }

            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        LinearLayout extraRow = new LinearLayout(this);

        Button textBtn = button("إضافة نص");
        textBtn.setOnClickListener(v -> addText());

        Button imageBtn = button("استيراد صورة");
        imageBtn.setOnClickListener(v -> importImage());

        extraRow.addView(textBtn,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        extraRow.addView(imageBtn,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        tools.addView(extraRow);

        LinearLayout zoomRow = new LinearLayout(this);

        Button zoomIn = button("تكبير +");
        zoomIn.setOnClickListener(v -> drawing.zoom(1.2f));

        Button zoomOut = button("تصغير -");
        zoomOut.setOnClickListener(v -> drawing.zoom(0.83f));

        Button resetZoom = button("إعادة العرض");
        resetZoom.setOnClickListener(v -> drawing.resetZoom());

        zoomRow.addView(zoomIn,
                new LinearLayout.LayoutParams(0, dp(45), 1));

        zoomRow.addView(zoomOut,
                new LinearLayout.LayoutParams(0, dp(45), 1));

        zoomRow.addView(resetZoom,
                new LinearLayout.LayoutParams(0, dp(45), 1));

        tools.addView(zoomRow);

        Button clear = button("مسح اللوحة");
        clear.setOnClickListener(v -> confirmClear());
        tools.addView(clear);

        Button export = button("حفظ الصورة PNG");
        export.setOnClickListener(v -> saveImage());
        tools.addView(export);

        ScrollView controlScroll = new ScrollView(this);
        controlScroll.addView(tools);

        root.addView(controlScroll,
                new LinearLayout.LayoutParams(-1, dp(260)));

        setContentView(root);
    }

    private Button button(String text) {

        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(TEXT);
        b.setTextSize(12);
        b.setAllCaps(false);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ALT);
        bg.setCornerRadius(dp(9));
        bg.setStroke(dp(1), 0xFF30363D);

        b.setBackground(bg);

        return b;
    }

    private TextView label(String text) {

        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(MUTED);
        t.setTextSize(13);
        t.setPadding(dp(4), dp(8), dp(4), dp(4));

        return t;
    }

    private void addTool(
            LinearLayout row, String title, String tool) {

        Button b = button(title);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-2, dp(46));

        p.setMargins(dp(3), dp(3), dp(3), dp(3));

        row.addView(b, p);

        b.setOnClickListener(v -> {

            currentTool = tool;
            drawing.setTool(tool);

            toolStatus.setText("الأداة الحالية: " + title);
        });
    }

    private void chooseColor() {

        EditText input = new EditText(this);

        input.setHint("#FF0000");
        input.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("اختيار لون HEX")
                .setView(input)
                .setPositiveButton("اختيار", (d, w) -> {

                    try {

                        String value =
                                input.getText().toString().trim();

                        if (!value.startsWith("#")) {
                            value = "#" + value;
                        }

                        currentColor = Color.parseColor(value);
                        drawing.setColor(currentColor);

                    } catch (Exception e) {

                        Toast.makeText(this,
                                "كود اللون غير صحيح",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void addText() {

        EditText input = new EditText(this);
        input.setHint("اكتب النص هنا");

        new AlertDialog.Builder(this)
                .setTitle("إضافة نص")
                .setView(input)
                .setPositiveButton("إضافة", (d, w) -> {

                    String value =
                            input.getText().toString();

                    if (!value.isEmpty()) {
                        drawing.addText(value);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private static final int IMAGE_REQUEST = 100;

    private void importImage() {

        Intent intent =
                new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST &&
                resultCode == RESULT_OK &&
                data != null) {

            try {

                Uri uri = data.getData();

                InputStream input =
                        getContentResolver().openInputStream(uri);

                Bitmap bitmap = BitmapFactory.decodeStream(input);

                if (input != null) input.close();

                if (bitmap != null) {
                    drawing.addImage(bitmap);
                }

            } catch (Exception e) {

                Toast.makeText(this,
                        "تعذر فتح الصورة",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveImage() {

        try {

            Bitmap bitmap = drawing.exportBitmap();

            String name = "Drawing_" +
                    System.currentTimeMillis() + ".png";

            if (Build.VERSION.SDK_INT >= 29) {

                ContentValues values = new ContentValues();

                values.put(MediaStore.Images.Media.DISPLAY_NAME,
                        name);

                values.put(MediaStore.Images.Media.MIME_TYPE,
                        "image/png");

                values.put(MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES +
                                "/KlencodDrawings");

                Uri uri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        values);

                if (uri == null) {
                    bitmap.recycle();
                    return;
                }

                OutputStream out =
                        getContentResolver().openOutputStream(uri);

                if (out != null) {

                    bitmap.compress(
                            Bitmap.CompressFormat.PNG, 100, out);

                    out.close();
                }

                bitmap.recycle();

                Toast.makeText(this,
                        "تم حفظ الصورة بنجاح",
                        Toast.LENGTH_LONG).show();

            } else {

                Toast.makeText(this,
                        "الحفظ متاح مباشرة على Android 10+",
                        Toast.LENGTH_LONG).show();

                bitmap.recycle();
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "خطأ أثناء الحفظ: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmClear() {

        new AlertDialog.Builder(this)
                .setTitle("مسح اللوحة")
                .setMessage("هل تريد مسح كل العناصر؟")
                .setPositiveButton("مسح",
                        (d, w) -> drawing.clear())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // =================================================
    // DRAWING ENGINE - OBJECT SYSTEM
    // =================================================

    private static class DrawingView extends View {

        private static final int HANDLE_SIZE = 18;

        private final ArrayList<DrawObject> objects =
                new ArrayList<>();

        private final ArrayList<ArrayList<DrawObject>> undoStack =
                new ArrayList<>();

        private final ArrayList<ArrayList<DrawObject>> redoStack =
                new ArrayList<>();

        private int color = Color.RED;
        private int opacity = 255;

        private float brushSize = 10f;

        private String tool = "PEN";

        private DrawObject selected;

        private Path drawingPath;

        private float startX, startY;
        private float lastX, lastY;

        private float scale = 1f;
        private float offsetX = 0;
        private float offsetY = 0;

        private boolean drawingNow = false;
        private boolean movingObject = false;
        private boolean resizingObject = false;
        private boolean pinching = false;

        private float previousDistance;
        private float previousAngle;

        private float previousMidX;
        private float previousMidY;

        private float initialCenterX;
        private float initialCenterY;

        private float originalWidth;
        private float originalHeight;

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint selectionPaint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private DrawingView(Activity activity) {
            super(activity);
            setBackgroundColor(Color.WHITE);
        }

        // ------------------------------------------------
        // OBJECT
        // ------------------------------------------------

        private static class DrawObject {

            String type;

            RectF bounds = new RectF();

            float rotation = 0;

            int color = Color.RED;
            int alpha = 255;

            float strokeWidth = 10;

            String text;

            Bitmap bitmap;

            Path path;

            boolean flipX;
            boolean flipY;

            float baseWidth = 1;
            float baseHeight = 1;

            DrawObject copy() {

                DrawObject o = new DrawObject();

                o.type = type;
                o.bounds = new RectF(bounds);
                o.rotation = rotation;

                o.color = color;
                o.alpha = alpha;
                o.strokeWidth = strokeWidth;

                o.text = text;
                o.bitmap = bitmap;

                o.path = path == null ? null :
                        new Path(path);

                o.flipX = flipX;
                o.flipY = flipY;

                o.baseWidth = baseWidth;
                o.baseHeight = baseHeight;

                return o;
            }
        }

        private ArrayList<DrawObject> copyObjects() {

            ArrayList<DrawObject> copy =
                    new ArrayList<>();

            for (DrawObject o : objects) {
                copy.add(o.copy());
            }

            return copy;
        }

        private void saveUndo() {

            undoStack.add(copyObjects());

            if (undoStack.size() > 30) {
                undoStack.remove(0);
            }

            redoStack.clear();
        }

        public void undo() {

            if (undoStack.isEmpty()) return;

            redoStack.add(copyObjects());

            objects.clear();
            objects.addAll(
                    undoStack.remove(undoStack.size() - 1));

            selected = null;

            invalidate();
        }

        public void redo() {

            if (redoStack.isEmpty()) return;

            undoStack.add(copyObjects());

            objects.clear();
            objects.addAll(
                    redoStack.remove(redoStack.size() - 1));

            selected = null;

            invalidate();
        }

        // ------------------------------------------------
        // SETTINGS
        // ------------------------------------------------

        public void setColor(int c) {
            color = c;
        }

        public void setBrushSize(float s) {
            brushSize = s;
        }

        public void setOpacity(int a) {
            opacity = a;
        }

        public void setTool(String t) {

            tool = t;

            drawingNow = false;
            drawingPath = null;

            if (!"SELECT".equals(t)) {
                selected = null;
            }

            invalidate();
        }

        // ------------------------------------------------
        // ADD OBJECTS
        // ------------------------------------------------

        public void addText(String value) {

            saveUndo();

            DrawObject o = new DrawObject();

            o.type = "TEXT";
            o.text = value;

            o.color = color;
            o.alpha = opacity;

            o.bounds.set(50, 50, 50 + Math.max(
                    100, value.length() * 30), 115);

            o.baseWidth = o.bounds.width();
            o.baseHeight = o.bounds.height();

            objects.add(o);
            selected = o;

            tool = "SELECT";

            invalidate();
        }

        public void addImage(Bitmap image) {

            if (image == null) return;

            saveUndo();

            DrawObject o = new DrawObject();

            o.type = "IMAGE";
            o.bitmap = image;

            float maxW = Math.max(100, getWidth() * 0.6f);
            float maxH = Math.max(100, getHeight() * 0.6f);

            float ratio = Math.min(
                    maxW / image.getWidth(),
                    maxH / image.getHeight());

            float w = image.getWidth() * ratio;
            float h = image.getHeight() * ratio;

            float x = (getWidth() - w) / 2f;
            float y = (getHeight() - h) / 2f;

            o.bounds.set(x, y, x + w, y + h);

            o.baseWidth = w;
            o.baseHeight = h;

            objects.add(o);
            selected = o;

            tool = "SELECT";

            invalidate();
        }

        public void deleteSelected() {

            if (selected == null) return;

            saveUndo();

            objects.remove(selected);
            selected = null;

            invalidate();
        }

        public void clear() {

            if (objects.isEmpty()) return;

            saveUndo();

            objects.clear();
            selected = null;

            invalidate();
        }

        // ------------------------------------------------
        // ZOOM
        // ------------------------------------------------

        public void zoom(float factor) {

            scale *= factor;

            scale = Math.max(0.3f,
                    Math.min(scale, 5f));

            invalidate();
        }

        public void resetZoom() {

            scale = 1;
            offsetX = 0;
            offsetY = 0;

            invalidate();
        }

        // ------------------------------------------------
        // PAINT
        // ------------------------------------------------

        private Paint createPaint(DrawObject o) {

            Paint p = new Paint(
                    Paint.ANTI_ALIAS_FLAG |
                            Paint.FILTER_BITMAP_FLAG);

            p.setColor(o.color);
            p.setAlpha(o.alpha);

            p.setStrokeWidth(o.strokeWidth);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);

            p.setStyle(Paint.Style.STROKE);

            return p;
        }

        // ------------------------------------------------
        // DRAW OBJECT
        // ------------------------------------------------

        private void drawObject(
                Canvas canvas, DrawObject o) {

            if (o == null) return;

            canvas.save();

            float cx = o.bounds.centerX();
            float cy = o.bounds.centerY();

            canvas.rotate(o.rotation, cx, cy);

            canvas.translate(
                    o.bounds.left,
                    o.bounds.top);

            float sx = o.bounds.width() /
                    Math.max(1, o.baseWidth);

            float sy = o.bounds.height() /
                    Math.max(1, o.baseHeight);

            if (o.flipX) sx = -sx;
            if (o.flipY) sy = -sy;

            if (o.flipX) {
                canvas.translate(o.baseWidth, 0);
            }

            if (o.flipY) {
                canvas.translate(0, o.baseHeight);
            }

            canvas.scale(sx, sy);

            Paint p = createPaint(o);

            float w = o.baseWidth;
            float h = o.baseHeight;

            switch (o.type) {

                case "PEN":
                case "ERASER":

                    if (o.path != null) {

                        if ("ERASER".equals(o.type)) {
                            p.setColor(Color.WHITE);
                            p.setAlpha(255);
                        }

                        canvas.drawPath(o.path, p);
                    }

                    break;

                case "LINE":

                    canvas.drawLine(
                            0, 0, w, h, p);

                    break;

                case "RECT":

                    canvas.drawRect(
                            0, 0, w, h, p);

                    break;

                case "CIRCLE":

                    canvas.drawOval(
                            0, 0, w, h, p);

                    break;

                case "ARROW":

                    canvas.drawLine(
                            0, 0, w, h, p);

                    float angle = (float)Math.atan2(h, w);
                    float size = o.strokeWidth * 4;

                    Path arrow = new Path();

                    arrow.moveTo(w, h);

                    arrow.lineTo(
                            w - size * (float)Math.cos(angle - 0.5),
                            h - size * (float)Math.sin(angle - 0.5));

                    arrow.moveTo(w, h);

                    arrow.lineTo(
                            w - size * (float)Math.cos(angle + 0.5),
                            h - size * (float)Math.sin(angle + 0.5));

                    canvas.drawPath(arrow, p);

                    break;

                case "TEXT":

                    p.setStyle(Paint.Style.FILL);
                    p.setTextSize(Math.min(48, h * 0.75f));
                    p.setTypeface(Typeface.DEFAULT_BOLD);

                    canvas.drawText(
                            o.text, 0, h * 0.75f, p);

                    break;

                case "IMAGE":

                    if (o.bitmap != null &&
                            !o.bitmap.isRecycled()) {

                        Paint imagePaint = new Paint(
                                Paint.ANTI_ALIAS_FLAG |
                                        Paint.FILTER_BITMAP_FLAG);

                        imagePaint.setAlpha(o.alpha);

                        canvas.drawBitmap(
                                o.bitmap,
                                null,
                                new RectF(0, 0, w, h),
                                imagePaint);
                    }

                    break;
            }

            canvas.restore();
        }

        // ------------------------------------------------
        // SELECTION
        // ------------------------------------------------

        private void drawSelection(Canvas canvas) {

            if (selected == null) return;

            canvas.save();

            float cx = selected.bounds.centerX();
            float cy = selected.bounds.centerY();

            canvas.rotate(selected.rotation, cx, cy);

            Paint border = new Paint(
                    Paint.ANTI_ALIAS_FLAG);

            border.setColor(0xFF1F6FEB);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(2);

            canvas.drawRect(
                    selected.bounds, border);

            Paint handles = new Paint(
                    Paint.ANTI_ALIAS_FLAG);

            handles.setColor(Color.WHITE);
            handles.setStyle(Paint.Style.FILL);

            float s = HANDLE_SIZE;

            canvas.drawCircle(
                    selected.bounds.left,
                    selected.bounds.top, s / 2f, handles);

            canvas.drawCircle(
                    selected.bounds.right,
                    selected.bounds.top, s / 2f, handles);

            canvas.drawCircle(
                    selected.bounds.left,
                    selected.bounds.bottom, s / 2f, handles);

            canvas.drawCircle(
                    selected.bounds.right,
                    selected.bounds.bottom, s / 2f, handles);

            handles.setColor(0xFF1F6FEB);

            canvas.drawCircle(
                    selected.bounds.left,
                    selected.bounds.top, s / 2f, border);

            canvas.drawCircle(
                    selected.bounds.right,
                    selected.bounds.top, s / 2f, border);

            canvas.drawCircle(
                    selected.bounds.left,
                    selected.bounds.bottom, s / 2f, border);

            canvas.drawCircle(
                    selected.bounds.right,
                    selected.bounds.bottom, s / 2f, border);

            canvas.restore();
        }

        // ------------------------------------------------
        // EXPORT
        // ------------------------------------------------

        public Bitmap exportBitmap() {

            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());

            Bitmap result = Bitmap.createBitmap(
                    w, h, Bitmap.Config.ARGB_8888);

            Canvas canvas = new Canvas(result);

            canvas.drawColor(Color.WHITE);

            canvas.save();

            canvas.translate(offsetX, offsetY);
            canvas.scale(scale, scale);

            for (DrawObject o : objects) {
                drawObject(canvas, o);
            }

            canvas.restore();

            return result;
        }

        @Override
        protected void onDraw(Canvas canvas) {

            super.onDraw(canvas);

            canvas.save();

            canvas.translate(offsetX, offsetY);
            canvas.scale(scale, scale);

            for (DrawObject o : objects) {
                drawObject(canvas, o);
            }

            if (drawingNow && drawingPath != null) {

                Paint p = new Paint(
                        Paint.ANTI_ALIAS_FLAG);

                p.setColor(color);
                p.setAlpha(opacity);
                p.setStrokeWidth(brushSize);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setStyle(Paint.Style.STROKE);

                if ("ERASER".equals(tool)) {
                    p.setColor(Color.WHITE);
                    p.setAlpha(255);
                }

                if ("PEN".equals(tool) ||
                        "ERASER".equals(tool)) {

                    canvas.drawPath(drawingPath, p);

                } else {

                    drawPreviewShape(canvas, p);
                }
            }

            if (selected != null &&
                    "SELECT".equals(tool)) {

                drawSelection(canvas);
            }

            canvas.restore();
        }

        private void drawPreviewShape(
                Canvas canvas, Paint p) {

            float l = Math.min(startX, lastX);
            float t = Math.min(startY, lastY);

            float r = Math.max(startX, lastX);
            float b = Math.max(startY, lastY);

            switch (tool) {

                case "LINE":
                    canvas.drawLine(
                            startX, startY, lastX, lastY, p);
                    break;

                case "RECT":
                    canvas.drawRect(l, t, r, b, p);
                    break;

                case "CIRCLE":
                    canvas.drawOval(l, t, r, b, p);
                    break;

                case "ARROW":

                    canvas.drawLine(
                            startX, startY, lastX, lastY, p);

                    float angle = (float)Math.atan2(
                            lastY - startY,
                            lastX - startX);

                    float size = brushSize * 4;

                    Path arrow = new Path();

                    arrow.moveTo(lastX, lastY);

                    arrow.lineTo(
                            lastX - size *
                                    (float)Math.cos(angle - 0.5),
                            lastY - size *
                                    (float)Math.sin(angle - 0.5));

                    arrow.moveTo(lastX, lastY);

                    arrow.lineTo(
                            lastX - size *
                                    (float)Math.cos(angle + 0.5),
                            lastY - size *
                                    (float)Math.sin(angle + 0.5));

                    canvas.drawPath(arrow, p);
                    break;
            }
        }

        // ------------------------------------------------
        // CREATE DRAWN OBJECT
        // ------------------------------------------------

        private void finishDrawing() {

            if (!drawingNow) return;

            drawingNow = false;

            float l = Math.min(startX, lastX);
            float t = Math.min(startY, lastY);

            float r = Math.max(startX, lastX);
            float b = Math.max(startY, lastY);

            if ("PEN".equals(tool) ||
                    "ERASER".equals(tool)) {

                RectF bounds = new RectF();

                drawingPath.computeBounds(bounds, true);

                float padding = brushSize + 2;

                l = bounds.left - padding;
                t = bounds.top - padding;

                r = bounds.right + padding;
                b = bounds.bottom + padding;

                if (r - l < 1) r = l + 1;
                if (b - t < 1) b = t + 1;

                Matrix matrix = new Matrix();

                matrix.setTranslate(-l, -t);

                Path localPath = new Path();

                drawingPath.transform(matrix, localPath);

                DrawObject o = new DrawObject();

                o.type = tool;
                o.path = localPath;

                o.color = color;
                o.alpha = opacity;
                o.strokeWidth = brushSize;

                o.bounds.set(l, t, r, b);

                o.baseWidth = r - l;
                o.baseHeight = b - t;

                objects.add(o);

            } else {

                if (Math.abs(lastX - startX) < 2 &&
                        Math.abs(lastY - startY) < 2) {
                    drawingPath = null;
                    invalidate();
                    return;
                }

                DrawObject o = new DrawObject();

                o.type = tool;

                o.color = color;
                o.alpha = opacity;
                o.strokeWidth = brushSize;

                o.bounds.set(l, t, r, b);

                o.baseWidth = Math.max(1, r - l);
                o.baseHeight = Math.max(1, b - t);

                o.flipX = lastX < startX;
                o.flipY = lastY < startY;

                objects.add(o);
            }

            drawingPath = null;

            selected = objects.get(objects.size() - 1);

            invalidate();
        }

        // ------------------------------------------------
        // HIT TEST
        // ------------------------------------------------

        private boolean contains(
                DrawObject o, float x, float y) {

            float cx = o.bounds.centerX();
            float cy = o.bounds.centerY();

            Matrix matrix = new Matrix();

            matrix.setRotate(
                    -o.rotation, cx, cy);

            float[] point = {x, y};

            matrix.mapPoints(point);

            return o.bounds.contains(
                    point[0], point[1]);
        }

        private DrawObject findObject(
                float x, float y) {

            for (int i = objects.size() - 1;
                 i >= 0; i--) {

                DrawObject o = objects.get(i);

                if (contains(o, x, y)) {
                    return o;
                }
            }

            return null;
        }

        private boolean onHandle(
                float x, float y) {

            if (selected == null) return false;

            float cx = selected.bounds.centerX();
            float cy = selected.bounds.centerY();

            Matrix matrix = new Matrix();

            matrix.setRotate(
                    -selected.rotation, cx, cy);

            float[] point = {x, y};

            matrix.mapPoints(point);

            float hx = selected.bounds.right;
            float hy = selected.bounds.bottom;

            float distance = (float)Math.hypot(
                    point[0] - hx,
                    point[1] - hy);

            return distance < HANDLE_SIZE * 2;
        }

        // ------------------------------------------------
        // TOUCH
        // ------------------------------------------------

        private float convertX(float x) {
            return (x - offsetX) / scale;
        }

        private float convertY(float y) {
            return (y - offsetY) / scale;
        }

        private float distance(MotionEvent e) {

            float dx = e.getX(0) - e.getX(1);
            float dy = e.getY(0) - e.getY(1);

            return (float)Math.hypot(dx, dy);
        }

        private float angle(MotionEvent e) {

            return (float)Math.toDegrees(
                    Math.atan2(
                            e.getY(1) - e.getY(0),
                            e.getX(1) - e.getX(0)));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            float x = convertX(event.getX());
            float y = convertY(event.getY());

            switch (event.getActionMasked()) {

                case MotionEvent.ACTION_DOWN:

                    if ("SELECT".equals(tool)) {

                        movingObject = false;
                        resizingObject = false;

                        if (selected != null &&
                                onHandle(x, y)) {

                            saveUndo();

                            resizingObject = true;

                            originalWidth =
                                    selected.bounds.width();

                            originalHeight =
                                    selected.bounds.height();

                            startX = x;
                            startY = y;

                            return true;
                        }

                        DrawObject found =
                                findObject(x, y);

                        if (found != null) {

                            if (found != selected) {
                                selected = found;
                                invalidate();
                            }

                            saveUndo();

                            movingObject = true;

                            startX = x;
                            startY = y;

                            return true;

                        } else {

                            selected = null;
                            invalidate();

                            return true;
                        }
                    }

                    saveUndo();

                    startX = x;
                    startY = y;

                    lastX = x;
                    lastY = y;

                    drawingPath = new Path();

                    drawingNow = true;

                    if ("PEN".equals(tool) ||
                            "ERASER".equals(tool)) {

                        drawingPath.moveTo(x, y);
                    }

                    invalidate();

                    return true;

                case MotionEvent.ACTION_POINTER_DOWN:

                    if ("SELECT".equals(tool) &&
                            selected != null &&
                            event.getPointerCount() >= 2) {

                        pinching = true;

                        movingObject = false;
                        resizingObject = false;

                        previousDistance = distance(event);
                        previousAngle = angle(event);

                        previousMidX =
                                (event.getX(0) + event.getX(1)) / 2f;

                        previousMidY =
                                (event.getY(0) + event.getY(1)) / 2f;

                        initialCenterX =
                                selected.bounds.centerX();

                        initialCenterY =
                                selected.bounds.centerY();

                        originalWidth =
                                selected.bounds.width();

                        originalHeight =
                                selected.bounds.height();

                        saveUndo();

                        return true;
                    }

                    return true;

                case MotionEvent.ACTION_MOVE:

                    if (pinching &&
                            event.getPointerCount() >= 2 &&
                            selected != null) {

                        float newDistance = distance(event);
                        float newAngle = angle(event);

                        float factor = newDistance /
                                Math.max(1, previousDistance);

                        float newW = originalWidth * factor;
                        float newH = originalHeight * factor;

                        newW = Math.max(20, Math.min(newW, 3000));
                        newH = Math.max(20, Math.min(newH, 3000));

                        float midX =
                                (event.getX(0) + event.getX(1)) / 2f;

                        float midY =
                                (event.getY(0) + event.getY(1)) / 2f;

                        float moveX =
                                (midX - previousMidX) / scale;

                        float moveY =
                                (midY - previousMidY) / scale;

                        float cx = initialCenterX + moveX;
                        float cy = initialCenterY + moveY;

                        selected.bounds.set(
                                cx - newW / 2f,
                                cy - newH / 2f,
                                cx + newW / 2f,
                                cy + newH / 2f);

                        selected.rotation +=
                                newAngle - previousAngle;

                        invalidate();

                        return true;
                    }

                    if (movingObject && selected != null) {

                        float dx = x - startX;
                        float dy = y - startY;

                        selected.bounds.offset(dx, dy);

                        startX = x;
                        startY = y;

                        invalidate();

                        return true;
                    }

                    if (resizingObject && selected != null) {

                        float dx = x - startX;
                        float dy = y - startY;

                        float newW = Math.max(
                                20, originalWidth + dx);

                        float newH = Math.max(
                                20, originalHeight + dy);

                        selected.bounds.right =
                                selected.bounds.left + newW;

                        selected.bounds.bottom =
                                selected.bounds.top + newH;

                        invalidate();

                        return true;
                    }

                    if (drawingNow) {

                        lastX = x;
                        lastY = y;

                        if (drawingPath != null &&
                                ("PEN".equals(tool) ||
                                        "ERASER".equals(tool))) {

                            drawingPath.lineTo(x, y);
                        }

                        invalidate();
                    }

                    return true;

                case MotionEvent.ACTION_POINTER_UP:

                    if (pinching) {
                        pinching = false;
                        movingObject = false;
                        resizingObject = false;
                    }

                    return true;

                case MotionEvent.ACTION_UP:

                    if (pinching) {
                        pinching = false;
                        return true;
                    }

                    if (movingObject || resizingObject) {

                        movingObject = false;
                        resizingObject = false;

                        invalidate();

                        return true;
                    }

                    if (drawingNow) {

                        lastX = x;
                        lastY = y;

                        finishDrawing();

                        return true;
                    }

                    return true;
            }

            return true;
        }
    }
}