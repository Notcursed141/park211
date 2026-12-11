package com.dima.dashagift;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class QuizContent {

    private final List<QuizQuestion> questions = List.of(
            new QuizQuestion(
                    "Где мы познакомились?",
                    List.of("В зале", "В кафе", "В парке", "В кино"),
                    "В зале",
                    "23 октября. В зале. С этого всё началось."
            ),
            new QuizQuestion(
                    "Когда мы первый раз пошли гулять?",
                    List.of("30 октября", "23 октября", "14 ноября", "18 ноября"),
                    "30 октября",
                    "30 октября. Мы встретились возле зала."
            ),
            new QuizQuestion(
                    "Когда я тебе признался?",
                    List.of("14 ноября", "18 ноября", "20 ноября", "30 октября"),
                    "14 ноября",
                    "14 ноября. В тот день я сказал тебе правду."
            ),
            new QuizQuestion(
                    "Когда ты сказала «да»?",
                    List.of("18 ноября", "14 ноября", "20 ноября", "23 октября"),
                    "18 ноября",
                    "18 ноября. Ты сказала да."
            ),
            new QuizQuestion(
                    "Когда мы поцеловались в первый раз?",
                    List.of("20 ноября", "18 ноября", "14 ноября", "30 октября"),
                    "20 ноября",
                    "20 ноября. Наш первый поцелуй."
            )
    );

    private final List<TimelineItem> timeline = List.of(
            new TimelineItem("23 октября", "познакомились в зале"),
            new TimelineItem("30 октября", "первый раз пошли гулять возле зала"),
            new TimelineItem("14 ноября", "Дима признался"),
            new TimelineItem("18 ноября", "Даша сказала да"),
            new TimelineItem("20 ноября", "первый поцелуй")
    );

    private final String letter = "Даша. Я собрал это не чтобы проверить тебя. Я собрал это, чтобы ты увидела: я помню. По дням. С самого зала. Когда скучаю, включаю Park Music — Onda Andar. Спасибо, что сказала да. Мне дорого всё, что между нами, и я хочу беречь это. Твой Пупс.";

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public List<TimelineItem> getTimeline() {
        return timeline;
    }

    public String getLetter() {
        return letter;
    }
}
