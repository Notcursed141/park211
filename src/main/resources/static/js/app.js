(() => {
    const introScreen = document.getElementById('intro-screen');
    const quizScreen = document.getElementById('quiz-screen');
    const finalScreen = document.getElementById('final-screen');
    const startBtn = document.getElementById('start-btn');
    const restartBtn = document.getElementById('restart-btn');
    const progress = document.getElementById('progress');
    const progressBar = document.getElementById('progress-bar');
    const progressFill = document.getElementById('progress-fill');
    const questionTitle = document.getElementById('question-title');
    const optionsContainer = document.getElementById('options');
    const feedback = document.getElementById('feedback');
    const memory = document.getElementById('memory');
    const gallery = document.getElementById('gallery');

    const questions = Array.isArray(QUESTIONS) ? QUESTIONS : [];
    let currentIndex = 0;
    let locked = false;
    let advanceTimer = null;

    function showScreen(screen) {
        [introScreen, quizScreen, finalScreen].forEach((el) => el.classList.remove('active'));
        screen.classList.add('active');
        window.scrollTo({ top: 0, behavior: 'auto' });
    }

    function clearHash() {
        if (window.location.hash) {
            history.replaceState(null, '', window.location.pathname + window.location.search);
        }
    }

    function openGallery() {
        showScreen(finalScreen);
        if (gallery) {
            gallery.scrollIntoView({ behavior: 'auto', block: 'start' });
        }
    }

    function updateProgress() {
        const total = questions.length || 5;
        const current = Math.min(currentIndex + 1, total);
        progress.textContent = `Вопрос ${current} из ${total}`;
        progressFill.style.width = `${(current / total) * 100}%`;
        progressBar.setAttribute('aria-valuemax', String(total));
        progressBar.setAttribute('aria-valuenow', String(current));
    }

    function clearFeedback() {
        feedback.textContent = '';
        memory.textContent = '';
        memory.classList.remove('visible');
    }

    function shuffle(list) {
        const arr = [...list];
        for (let i = arr.length - 1; i > 0; i -= 1) {
            const j = Math.floor(Math.random() * (i + 1));
            [arr[i], arr[j]] = [arr[j], arr[i]];
        }
        return arr;
    }

    function renderQuestion() {
        locked = false;
        clearFeedback();
        const q = questions[currentIndex];
        if (!q) {
            showScreen(finalScreen);
            return;
        }

        updateProgress();
        questionTitle.textContent = q.question;
        optionsContainer.innerHTML = '';

        shuffle(q.options).forEach((option) => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'option-btn';
            btn.textContent = option;
            btn.addEventListener('click', () => handleAnswer(option, btn));
            optionsContainer.appendChild(btn);
        });
    }

    function handleAnswer(selected, selectedBtn) {
        if (locked) return;
        const q = questions[currentIndex];
        if (!q) return;

        if (selected !== q.correctAnswer) {
            feedback.textContent = 'Не это. Вспомни ещё раз.';
            memory.textContent = '';
            memory.classList.remove('visible');
            selectedBtn.classList.add('muted');
            return;
        }

        locked = true;
        feedback.textContent = '';
        memory.textContent = q.memory;
        memory.classList.add('visible');

        const buttons = optionsContainer.querySelectorAll('button');
        buttons.forEach((btn) => {
            btn.disabled = true;
            if (btn.textContent === q.correctAnswer) {
                btn.classList.add('correct');
            } else {
                btn.classList.add('muted');
            }
        });

        clearTimeout(advanceTimer);
        advanceTimer = setTimeout(() => {
            currentIndex += 1;
            if (currentIndex < questions.length) {
                renderQuestion();
            } else {
                showScreen(finalScreen);
            }
        }, 1000);
    }

    function startQuiz() {
        clearHash();
        currentIndex = 0;
        showScreen(quizScreen);
        renderQuestion();
    }

    function restartQuiz() {
        clearTimeout(advanceTimer);
        clearHash();
        currentIndex = 0;
        locked = false;
        showScreen(introScreen);
        clearFeedback();
        updateProgress();
        questionTitle.textContent = '';
        optionsContainer.innerHTML = '';
    }

    startBtn.addEventListener('click', startQuiz);
    restartBtn.addEventListener('click', restartQuiz);
    window.addEventListener('hashchange', () => {
        if (window.location.hash === '#gallery') {
            openGallery();
        }
    });

    updateProgress();
    if (document.body.dataset.openGallery === 'true' || window.location.hash === '#gallery') {
        openGallery();
    }
})();
