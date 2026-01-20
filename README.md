# automata-toolkit

Инструмент для работы с конечными автоматами и регулярными выражениями: строит автомат по regex, переводит НКА в ДКА, минимизирует его, переводит обратно в regex и проверяет два автомата на эквивалентность языков. Есть CLI и небольшой веб-интерфейс поверх тех же операций.

Под капотом — классические алгоритмы теории формальных языков: построение Томпсона, построение подмножеств, разбиение на классы эквивалентности по Майхиллу — Нероуду и метод исключения состояний (теорема Клини). Подробности и формулировки теорем — в [`Theory/`](Theory), ссылки ниже.

## Что умеет

- `nfa <pattern>` — regex → НКА (построение Томпсона)
- `dfa` — НКА → ДКА (построение подмножеств)
- `minimize` — ДКА → минимальный ДКА (разбиение на классы эквивалентности)
- `regex` — автомат → regex (метод исключения состояний, теорема Клини)
- `equivalent` — два автомата → да/нет, задают ли они один язык
- `serve` — веб-интерфейс поверх этих пяти операций

Все команды читают и пишут один и тот же текстовый формат автомата, поэтому их можно соединять пайпами:

```
regex --[nfa]--> НКА --[dfa]--> ДКА --[minimize]--> минимальный ДКА --[regex]--> regex
```

Можно, например, закинуть в тулкит громоздкий регэксп и посмотреть, во что схлопнется минимальный автомат для него — см. пример ниже.

Теория по каждому шагу — определения, формулировки теорем, ссылки на первоисточники:

- [Regex → НКА: конструкция Томпсона](Theory/regex-to-nfa.md)
- [НКА → ДКА: построение подмножеств](Theory/nfa-to-dfa.md)
- [Минимизация ДКА: теорема Майхилла — Нероуда](Theory/dfa-minimization.md)
- [Автомат → regex: теорема Клини](Theory/automaton-to-regex.md)
- [Проверка эквивалентности языков](Theory/equivalence.md)

## Стек

- Java 21
- Maven (стандартный layout, без внешних зависимостей в рантайме)
- JUnit 5 — тесты

## Как собрать и запустить

Понадобится JDK 21+ и Maven.

```bash
git clone <this repo>
cd Regex

mvn package
```

Запуск любой команды:

```bash
java -jar target/automata-toolkit.jar <команда> [аргументы]
```

Прогнать тесты: `mvn test`.

## Веб-интерфейс

Если не хочется возиться с консолью и пайпами — есть простой GUI поверх тех же пяти операций:

```bash
java -jar target/automata-toolkit.jar serve
```

и открыть [localhost:8080](http://localhost:8080). Это одна статическая HTML-страница (без фреймворков, без сборки фронтенда) и малюсенький бэкенд на встроенном в JDK `com.sun.net.httpserver.HttpServer` — никаких новых зависимостей. Страница — тот же конвейер `regex → nfa → dfa → minimize → regex`, только шаги — карточки с текстовыми полями вместо пайпов, и у каждого шага есть кнопка «использовать результат как вход следующего».

Порт можно поменять: `serve 9000`.

## Формат автомата

`regex`, `dfa` и `minimize` читают автомат из stdin в таком виде:

```
type=[deterministic]
states=[a,b,c]
alphabet=[0,1]
initial=[a]
accepting=[c]
transitions=[a>0>a,a>1>b,b>0>a,b>1>c,c>0>a,c>1>c]
```

`nfa`, `dfa` и `minimize` печатают автомат в этом же формате — отсюда и возможность соединять команды пайпами.

## Примеры

Перевести ДКА прямо в regex:

```bash
java -jar target/automata-toolkit.jar regex < examples/binary-ends-in-1.fsa
```

Собрать НКА по паттерну (построение Томпсона):

```bash
java -jar target/automata-toolkit.jar nfa "a(b|c)*d|a(b|c)*e"
```

Прогнать весь конвейер и посмотреть, как автомат на 26 состояний схлопывается в минимальный ДКА на 3 состояния:

```bash
java -jar target/automata-toolkit.jar nfa "a(b|c)*d|a(b|c)*e" \
  | java -jar target/automata-toolkit.jar dfa \
  | java -jar target/automata-toolkit.jar minimize
```

Результат — это в точности минимальный ДКА для `a(b|c)*(d|e)`: три состояния, пять переходов, хотя начали мы с гораздо более уродливого паттерна.

Проверить, что два regex задают один и тот же язык:

```bash
java -jar target/automata-toolkit.jar nfa "(a|b)*" > left.fsa
java -jar target/automata-toolkit.jar nfa "a*(ba*)*" > right.fsa
java -jar target/automata-toolkit.jar equivalent left.fsa right.fsa
# Equivalent.
```

Грамматика regex, которую понимает `nfa`: буквы/цифры/underscore как литералы, `|` — объединение, `*` — звезда Клини, скобки — группировка. Пустой паттерн или пустая группа `()` — это эпсилон (пустая строка).

## Структура проекта

```
Regex/
├── pom.xml                  # конфигурация Maven-сборки
├── README.md
├── .gitignore
├── examples/                # примеры автоматов в текстовом формате
│   └── binary-ends-in-1.fsa
├── Theory/                  # теория: определения, теоремы, ссылки на источники
│   ├── regex-to-nfa.md
│   ├── nfa-to-dfa.md
│   ├── dfa-minimization.md
│   ├── automaton-to-regex.md
│   └── equivalence.md
└── src/
    ├── main/
    │   ├── java/automata/   # исходный код, дерево пакетов — ниже
    │   └── resources/web/
    │       └── index.html   # веб-интерфейс: HTML+CSS+JS одним файлом
    └── test/java/automata/  # тесты JUnit 5, зеркалят пакеты ниже
```

Пакеты внутри `src/main/java/automata/`:

```
automata/
├── Main.java                    # точка входа CLI
├── model/
│   ├── FSA.java                 # структура автомата + базовые проверки
│   └── FsaType.java             # DETERMINISTIC / NON_DETERMINISTIC
├── io/
│   ├── FsaTextParser.java       # чтение текстового формата
│   ├── FsaTextWriter.java       # запись текстового формата
│   └── FsaFormatException.java
├── regex/
│   ├── RegexParser.java         # recursive descent парсер regex
│   ├── RegexNode.java           # AST regex (literal, concat, union, star, epsilon)
│   └── RegexParseException.java
├── convert/
│   ├── ThompsonBuilder.java     # regex AST -> НКА
│   ├── SubsetConstruction.java  # НКА -> ДКА
│   ├── DfaMinimizer.java        # ДКА -> минимальный ДКА
│   └── KleeneRegexBuilder.java  # автомат -> regex
├── compare/
│   └── EquivalenceChecker.java  # проверка эквивалентности языков
└── web/
    ├── WebServer.java           # HTTP-сервер для `serve` (JDK HttpServer, без фреймворков)
    └── JsonUtil.java            # минимальный JSON для запросов/ответов веб-интерфейса
```

## Тесты

```bash
mvn test
```

Каждый алгоритм покрыт отдельным тестом, плюс есть end-to-end тест на весь конвейер (`PipelineTest`), который прогоняет regex через все четыре преобразования и проверяет, что язык не меняется.

## Что можно добавить дальше

- Упростить regex, который выдаёт `regex` — метод исключения состояний корректен, но даёт очень длинные, избыточные выражения.
- Попробовать другой порядок исключения состояний в `KleeneRegexBuilder` и посмотреть, как меняется длина результата.
- В веб-интерфейсе — рисовать автомат как граф (кружки-состояния, стрелки-переходы) вместо голого текста, с анимацией построения подмножеств и разбиения на классы эквивалентности по шагам.
- Поддержать классы символов и `+`/`?` в грамматике regex.
