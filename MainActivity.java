package com.notkar.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.*;

public class MainActivity extends Activity {
    final String[] NAMES = {"Do","Re","Mi","Fa","Sol","La","Si"};
    final String[] ANSWERS = {
        "Mi","Fa","Sol","La","Si","Do","Re","Mi","Fa","Sol","La","Si",
        "Do","Re","Mi","Fa","Mi","Fa","Sol","La","Si","Do","Re"
    };
    final int[] IMAGES = {
        R.drawable.note_01,R.drawable.note_02,R.drawable.note_03,
        R.drawable.note_04,R.drawable.note_05,R.drawable.note_06,
        R.drawable.note_07,R.drawable.note_08,R.drawable.note_09,
        R.drawable.note_10,R.drawable.note_11,R.drawable.note_12,
        R.drawable.note_13,R.drawable.note_14,R.drawable.note_15,
        R.drawable.note_16,R.drawable.note_17,R.drawable.note_18,
        R.drawable.note_19,R.drawable.note_20,R.drawable.note_21,
        R.drawable.note_22,R.drawable.note_23
    };

    LinearLayout root, optionsBox;
    ImageView noteImage;
    TextView question, score, feedback;
    Button[] optionButtons = new Button[4];
    Button nextButton;
    Random random = new Random();
    ArrayList<Integer> order = new ArrayList<>();
    int current = 0, correct = 0, wrong = 0;
    boolean answered = false;

    int dp(float x) { return (int)(x * getResources().getDisplayMetrics().density + .5f); }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    TextView tv(String text, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        startQuiz();
    }

    void startQuiz() {
        order.clear();
        for (int i=0;i<IMAGES.length;i++) order.add(i);
        Collections.shuffle(order, random);
        current = correct = wrong = 0;
        buildQuestionScreen();
        showQuestion();
    }

    void buildQuestionScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(12),dp(16),dp(10));
        root.setBackgroundColor(Color.WHITE);

        TextView title = tv("Notkar", 24, Color.WHITE, true);
        title.setBackgroundColor(Color.rgb(49,94,158));
        title.setPadding(0,dp(12),0,dp(12));
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(58)));

        score = tv("", 15, Color.DKGRAY, false);
        score.setPadding(0,dp(8),0,dp(2));
        root.addView(score, new LinearLayout.LayoutParams(-1, dp(38)));

        noteImage = new ImageView(this);
        noteImage.setAdjustViewBounds(true);
        noteImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        root.addView(noteImage, new LinearLayout.LayoutParams(-1, 0, 1.0f));

        question = tv("این نت چیست؟", 23, Color.rgb(35,35,35), true);
        root.addView(question, new LinearLayout.LayoutParams(-1, dp(52)));

        optionsBox = new LinearLayout(this);
        optionsBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(optionsBox, new LinearLayout.LayoutParams(-1, dp(205)));

        for (int i=0;i<4;i++) {
            Button bt = new Button(this);
            bt.setTextSize(19);
            bt.setAllCaps(false);
            bt.setTextColor(Color.rgb(25,25,25));
            bt.setBackground(bg(Color.rgb(245,245,245), 18));
            final int pos = i;
            bt.setOnClickListener(v -> choose(pos));
            optionButtons[i] = bt;
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(46));
            p.setMargins(0,dp(4),0,dp(4));
            optionsBox.addView(bt,p);
        }

        feedback = tv("", 16, Color.DKGRAY, true);
        root.addView(feedback, new LinearLayout.LayoutParams(-1,dp(42)));

        nextButton = new Button(this);
        nextButton.setText("سؤال بعدی");
        nextButton.setTextSize(17);
        nextButton.setAllCaps(false);
        nextButton.setTextColor(Color.WHITE);
        nextButton.setBackground(bg(Color.rgb(49,94,158), 18));
        nextButton.setOnClickListener(v -> next());
        root.addView(nextButton, new LinearLayout.LayoutParams(-1,dp(50)));

        setContentView(root);
    }

    void showQuestion() {
        answered = false;
        int q = order.get(current);
        noteImage.setImageResource(IMAGES[q]);
        score.setText("سؤال " + (current+1) + " از " + order.size() +
                "    |    درست: " + correct + "    غلط: " + wrong);
        feedback.setText("");
        nextButton.setVisibility(View.GONE);

        ArrayList<String> choices = new ArrayList<>();
        choices.add(ANSWERS[q]);
        while (choices.size() < 4) {
            String n = NAMES[random.nextInt(NAMES.length)];
            if (!choices.contains(n)) choices.add(n);
        }
        Collections.shuffle(choices, random);
        for (int i=0;i<4;i++) {
            optionButtons[i].setText(choices.get(i));
            optionButtons[i].setEnabled(true);
            optionButtons[i].setTextColor(Color.rgb(25,25,25));
            optionButtons[i].setBackground(bg(Color.rgb(245,245,245), 18));
        }
    }

    void choose(int pos) {
        if (answered) return;
        answered = true;
        int q = order.get(current);
        String selected = optionButtons[pos].getText().toString();
        String right = ANSWERS[q];

        for (Button b : optionButtons) b.setEnabled(false);

        if (selected.equals(right)) {
            correct++;
            optionButtons[pos].setTextColor(Color.WHITE);
            optionButtons[pos].setBackground(bg(Color.rgb(46,173,85),18));
            feedback.setText("✅ درست!");
        } else {
            wrong++;
            optionButtons[pos].setTextColor(Color.WHITE);
            optionButtons[pos].setBackground(bg(Color.rgb(217,75,75),18));
            feedback.setText("❌ اشتباه — پاسخ صحیح: " + right);
            for (Button b : optionButtons) {
                if (b.getText().toString().equals(right)) {
                    b.setTextColor(Color.WHITE);
                    b.setBackground(bg(Color.rgb(46,173,85),18));
                }
            }
        }
        score.setText("سؤال " + (current+1) + " از " + order.size() +
                "    |    درست: " + correct + "    غلط: " + wrong);
        nextButton.setVisibility(View.VISIBLE);
    }

    void next() {
        current++;
        if (current >= order.size()) showResult();
        else showQuestion();
    }

    void showResult() {
        root.removeAllViews();
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = tv("Notkar", 28, Color.rgb(49,94,158), true);
        root.addView(title, new LinearLayout.LayoutParams(-1,dp(70)));

        TextView res = tv("نتیجه آزمون", 25, Color.DKGRAY, true);
        root.addView(res, new LinearLayout.LayoutParams(-1,dp(70)));

        TextView details = tv(
            "درست: " + correct + "\n\n" +
            "اشتباه: " + wrong + "\n\n" +
            "درصد موفقیت: " + Math.round(correct * 100f / order.size()) + "%",
            23, Color.DKGRAY, true);
        details.setPadding(dp(10),dp(20),dp(10),dp(20));
        root.addView(details, new LinearLayout.LayoutParams(-1,dp(230)));

        Button again = new Button(this);
        again.setText("شروع دوباره");
        again.setTextSize(19);
        again.setAllCaps(false);
        again.setTextColor(Color.WHITE);
        again.setBackground(bg(Color.rgb(46,173,85),18));
        again.setOnClickListener(v -> startQuiz());
        root.addView(again, new LinearLayout.LayoutParams(-1,dp(58)));
    }
}
