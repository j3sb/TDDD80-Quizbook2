package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.quizbook2.R;
import com.example.quizbook2.request.data.Answer;
import com.example.quizbook2.request.data.Question;

import java.util.ArrayList;


public class CreateQuestionFragment extends Fragment {
    private final int questionType;
    private final ArrayList<Answer> answers = new ArrayList<>();
    private ArrayList<Question> questions = new ArrayList<>();
    private final EditText title;


    public CreateQuestionFragment(int questionType, ArrayList<Question> questions, EditText title) {
        this.questionType = questionType;
        if(questions != null) {
            this.questions = questions;
        }
        this.title = title;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        //switches between the different question formats
        switch (questionType) {
            case 0:
                return inflater.inflate(R.layout.create_quiz_single_answer_quest, container, false);
            case 1:
                return inflater.inflate(R.layout.create_quiz_multi_answer_quest, container, false);
            case 2:
                return inflater.inflate(R.layout.create_quiz_input_answer_quest, container, false);
            default:
                return inflater.inflate(R.layout.create_quiz_input_answer_quest, container, false);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        switch(questionType) {
            //Adds the question to a list of question and sends it back to CreateQuizFragment for
            // each type of question
            case 0:

                Button addSingle = getView().findViewById(R.id.add_question_sing);
                addSingle.setOnClickListener(v -> {
                    createSingleQuestion();



                    FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                    fragmentManager.beginTransaction().replace(R.id.content_frame,
                            new CreateQuizFragment(title.getText().toString(), questions)).commit();
                });
                break;
            case 1:
                Button addMulti = getView().findViewById(R.id.add_question_mul);
                addMulti.setOnClickListener(v -> {
                    createMultiQuestion();

                    FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                    fragmentManager.beginTransaction().replace(R.id.content_frame,
                            new CreateQuizFragment(title.getText().toString(), questions)).commit();
                });
                break;
            case 2:

                Button addInput = getView().findViewById(R.id.add_question_input);
                addInput.setOnClickListener(v -> {
                    createInputQuestion();

                    FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                    fragmentManager.beginTransaction().replace(R.id.content_frame,
                            new CreateQuizFragment(title.getText().toString(), questions)).commit();
                });
                break;
        }
    }

    public void createInputQuestion(){
        // get string from inputs and create questions object for input answer question
        EditText questionText = getView().findViewById(R.id.question_input_text);
        EditText rightAnswer1 = getView().findViewById(R.id.input_answer_r1);
        EditText rightAnswer2 = getView().findViewById(R.id.input_answer_r2);
        EditText rightAnswer3 = getView().findViewById(R.id.input_answer_r3);
        EditText rightAnswer4 = getView().findViewById(R.id.input_answer_r4);
        Answer answer1 = new Answer();
        Answer answer2 = new Answer();
        Answer answer3 = new Answer();
        Answer answer4 = new Answer();
        answer1.setAnswer(rightAnswer1.getText().toString());
        answer1.setTrue(true);
        answer2.setAnswer(rightAnswer2.getText().toString());
        answer2.setTrue(true);
        answer3.setAnswer(rightAnswer3.getText().toString());
        answer3.setTrue(true);
        answer4.setAnswer(rightAnswer4.getText().toString());
        answer4.setTrue(true);
        answers.add(answer1);
        answers.add(answer2);
        answers.add(answer3);
        answers.add(answer4);
        for(int i = 0; i < answers.size(); i++){
            if(answers.get(i).getAnswer().equals("")){
                answers.remove(i);
            }
        }
        Question question = new Question();
        question.setAnswers(answers);
        question.setQuestion(questionText.getText().toString());
        question.setQuestionType(questionType);
        questions.add(question);
    }

    public void createMultiQuestion(){
        // get string from inputs and create questions object for mutli right answer question
        EditText questionText = getView().findViewById(R.id.mul_question_text);
        EditText rightAnswer1 = getView().findViewById(R.id.mul_answer_r1);
        EditText rightAnswer2 = getView().findViewById(R.id.mul_answer_r2);
        EditText rightAnswer3 = getView().findViewById(R.id.mul_answer_r3);
        EditText rightAnswer4 = getView().findViewById(R.id.mul_answer_r4);
        EditText wrongAnswer1 = getView().findViewById(R.id.mul_answer_w1);
        EditText wrongAnswer2 = getView().findViewById(R.id.mul_answer_w2);
        EditText wrongAnswer3 = getView().findViewById(R.id.mul_answer_w3);
        EditText wrongAnswer4 = getView().findViewById(R.id.mul_answer_w4);
        Answer answer1 = new Answer();
        Answer answer2 = new Answer();
        Answer answer3 = new Answer();
        Answer answer4 = new Answer();
        Answer answer5 = new Answer();
        Answer answer6 = new Answer();
        Answer answer7 = new Answer();
        Answer answer8 = new Answer();
        answer1.setAnswer(rightAnswer1.getText().toString());
        answer1.setTrue(true);
        answer2.setAnswer(rightAnswer2.getText().toString());
        answer2.setTrue(true);
        answer3.setAnswer(rightAnswer3.getText().toString());
        answer3.setTrue(true);
        answer4.setAnswer(rightAnswer4.getText().toString());
        answer4.setTrue(true);
        answer5.setAnswer(wrongAnswer1.getText().toString());
        answer5.setTrue(false);
        answer6.setAnswer(wrongAnswer2.getText().toString());
        answer6.setTrue(false);
        answer7.setAnswer(wrongAnswer3.getText().toString());
        answer7.setTrue(false);
        answer8.setAnswer(wrongAnswer4.getText().toString());
        answer8.setTrue(false);
        answers.add(answer1);
        answers.add(answer2);
        answers.add(answer3);
        answers.add(answer4);
        answers.add(answer5);
        answers.add(answer6);
        answers.add(answer7);
        answers.add(answer8);
        for(int i = 0; i < answers.size(); i++){
            if(answers.get(i).getAnswer().equals("")){
                answers.remove(i);
            }
        }
        Question question = new Question();
        question.setAnswers(answers);
        question.setQuestion(questionText.getText().toString());
        question.setQuestionType(questionType);
        questions.add(question);
    }
    
    public void createSingleQuestion(){
        // get string from inputs and create questions object for single right answer question
        EditText questionText = getView().findViewById(R.id.sing_question_text);
        EditText rightAnswer = getView().findViewById(R.id.sing_answer_r);
        EditText wrongAnswer1 = getView().findViewById(R.id.sing_answer_w1);
        EditText wrongAnswer2 = getView().findViewById(R.id.sing_answer_w2);
        EditText wrongAnswer3 = getView().findViewById(R.id.sing_answer_w3);
        Answer answer1 = new Answer();
        Answer answer2 = new Answer();
        Answer answer3 = new Answer();
        Answer answer4 = new Answer();
        answer1.setAnswer(rightAnswer.getText().toString());
        answer1.setTrue(true);
        answer2.setAnswer(wrongAnswer1.getText().toString());
        answer2.setTrue(false);
        answer3.setAnswer(wrongAnswer2.getText().toString());
        answer3.setTrue(false);
        answer4.setAnswer(wrongAnswer3.getText().toString());
        answer4.setTrue(false);
        answers.add(answer1);
        answers.add(answer2);
        answers.add(answer3);
        answers.add(answer4);
        for(int i = 0; i < answers.size(); i++){
            if(answers.get(i).getAnswer().equals("")){
                answers.remove(i);
            }
        }
        Question question = new Question();
        question.setAnswers(answers);
        question.setQuestion(questionText.getText().toString());
        question.setQuestionType(questionType);
        questions.add(question);
    }
}

