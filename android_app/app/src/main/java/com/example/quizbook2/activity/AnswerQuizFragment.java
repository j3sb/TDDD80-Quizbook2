package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.quizbook2.R;
import com.example.quizbook2.request.data.Answer;
import com.example.quizbook2.request.data.Question;
import com.example.quizbook2.request.data.Quiz;

import java.util.ArrayList;

public class AnswerQuizFragment extends Fragment {
    private final int SINGLE_CHOICE = 0;
    private final int MULTIPLE_CHOICE = 1;
    private final int INPUT_ANSWER = 2;

    private final Quiz quiz;
    private final ArrayList<Question> questions;
    private int questionNumber = 0;


    private RadioGroup radioGroup;
    private LinearLayout checkBoxGroup;
    private EditText inputAnswer;
    private TextView descriptor;

    private final ArrayList<Integer> rightAnswers = new ArrayList<>();


    public AnswerQuizFragment(Quiz quiz){
        this.quiz = quiz;
        questions = quiz.getQuestions();
    }

    public String getQuestionString(){
        return getQuestion().getQuestion();
    }

    public Question getQuestion(){
        return questions.get(questionNumber);
    }

    public ArrayList<Answer> getAnswers(){
        return questions.get(questionNumber).getAnswers();
    }

    public ArrayList<Integer> getRightAnswersIndex(){
        //collects all the indexes for the right answers in a list
        ArrayList<Integer> rightAnswerIndex = new ArrayList<>();
        for(int i = 0; i < getAnswers().size(); i++){
            if(getAnswers().get(i).isTrue()){
                rightAnswerIndex.add(i);
            }
        }
        return rightAnswerIndex;
    }
    public ArrayList<String> getRightAnswers(){
        //collects all the right answers in a list
        ArrayList<String> rightAnswers = new ArrayList<>();
        for(int i = 0; i < getAnswers().size(); i++){
            if(getAnswers().get(i).isTrue()){
                rightAnswers.add(getAnswers().get(i).getAnswer());
            }
        }
        return rightAnswers;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.answer_question, container, false);
    }
    @Override
    public void onViewCreated (@NonNull View view,
                               Bundle savedInstanceState) {
        //takes the user to the next question
        Button next = getView().findViewById(R.id.next);
        next.setOnClickListener(v -> next());

        //takes the user back to the previous question
        Button previous = getView().findViewById(R.id.previous);
        previous.setOnClickListener(v -> {
            if (questionNumber != 0) {

                questionNumber--;
                if(rightAnswers.contains(questionNumber)){
                    rightAnswers.remove((Object) questionNumber);
                    System.out.println("removed " + questionNumber);
                }
                showQuestion();
            }
        });

        radioGroup = getView().findViewById(R.id.radioGroup);
        checkBoxGroup = getView().findViewById(R.id.checkboxGroup);
        inputAnswer = getView().findViewById(R.id.inputAnswer);
        descriptor = getView().findViewById(R.id.question_descriptor);

        showQuestion(); //changes the screen to represent the current question
    }

    private void next(){
        //goes to the next question in the quiz
        checkAnswer();
        if(questionNumber < questions.size() - 1) {
            questionNumber++;
            showQuestion();
        }
        else{
            System.out.println("showing end");
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            System.out.println("score: " + rightAnswers);
            fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerFinishQuizFragment(rightAnswers.size(), quiz)).commit();
            System.out.println("transaction ended");
        }
    }

    public void checkAnswer(){
        //Compares the answers given by the user with the ones from the quiz
        System.out.println("checking answers, score is " + rightAnswers);
        switch(getQuestion().getQuestionType()){
            case SINGLE_CHOICE:
                RadioButton check = ((RadioButton) radioGroup.getChildAt(getRightAnswersIndex().get(0)));
                System.out.println("checking radio button: " + check.getText());
                if(check.isChecked()){
                    System.out.println("right single choice");
                    rightAnswers.add(questionNumber);
                }
                break;
            case MULTIPLE_CHOICE:
                System.out.println("added right for multiple, not sure tho");
                rightAnswers.add(questionNumber);
                for (int index = 0; index < checkBoxGroup.getChildCount(); index++)
                {
                    CheckBox checkBox = (CheckBox) checkBoxGroup.getChildAt(index);
                    if((getRightAnswersIndex().contains(index) && !checkBox.isChecked()) || (!getRightAnswersIndex().contains(index) && checkBox.isChecked())){
                        System.out.println("wrong answer in multiple choice");
                        rightAnswers.remove(rightAnswers.size() - 1);
                        return;
                    }
                }
                break;
            case INPUT_ANSWER:
                System.out.println("input");
                EditText inputAnswer = getView().findViewById(R.id.inputAnswer);
                String input = inputAnswer.getText().toString();
                if(getRightAnswers().contains(input)){
                    System.out.println("right input");
                    rightAnswers.add(questionNumber);
                }
                break;
            default:
                System.out.println("default wtf");
                break;
        }
    }

    private void showQuestion(){
        //Changes the text and options to fit the current question

        TextView question = getView().findViewById(R.id.QuestionHolder);
        question.setText(getQuestionString());

        radioGroup.setVisibility(View.GONE);
        checkBoxGroup.setVisibility(View.GONE);
        inputAnswer.setVisibility(View.GONE);


        switch(getQuestion().getQuestionType()){
            case SINGLE_CHOICE:
                // remove old radio buttons
                radioGroup.removeAllViews();
                // add radio buttons
                for (Answer answer: getAnswers()) {
                    RadioButton button = new RadioButton(this.getContext());
                    button.setText(answer.getAnswer());
                    radioGroup.addView(button);
                }
                // show radio buttons
                radioGroup.setVisibility(View.VISIBLE);
                // show right text in descriptor
                descriptor.setText(R.string.select1);
                break;
            case MULTIPLE_CHOICE:

                // remove old checkboxes
                checkBoxGroup.removeAllViews();
                // add checkboxes
                for (Answer answer: getAnswers()) {
                    CheckBox button = new CheckBox(this.getContext());
                    button.setText(answer.getAnswer());
                    checkBoxGroup.addView(button);
                }
                // show checkboxes
                checkBoxGroup.setVisibility(View.VISIBLE);
                // show right text in descriptor
                descriptor.setText(R.string.select_multiple);
                break;
            case INPUT_ANSWER:
                // text old text from input
                inputAnswer.setText("");
                // show input
                inputAnswer.setVisibility(View.VISIBLE);
                // show right text in descriptor
                descriptor.setText(R.string.input_answer);
                break;
            default:
                // something went wrong and show next question
                next();
        }
    }
}
