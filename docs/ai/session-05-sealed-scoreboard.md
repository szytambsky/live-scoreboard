 ▐▛███▛█   Claude Code v2.1.350
▝▜██████▀  Opus 5.5 · Claude Pro
 ▝▝   ▝▝   ~/IdeaProjects/live-scoreboard


❯ /find-skills Check the plan.md and QA-checklist.md files                      
in the docs/ folder and try to find skills that are relevant to the project and 
that bring real value, whether from an architectural perspective or from the    
perspective of someone reviewing the library                                    

  Listed 1 directory, called ccd_turn 2 times, ran 2 shell commands (ctrl+o to expand)

⏺ Several candidates look plausible, so I'll read the actual skill files and not
  rely on names and install counts.

  Called ccd_turn, ran 9 shell commands (ctrl+o to expand)

⏺ I recommend three skills: java-junit, codebase-design and java-docs. I read
  the skill files as well as the install counts, because several popular matches
  would work against your plan. Nothing is installed and no project files
  changed.

  Worth installing

  Skill: java-junit (https://skills.sh/github/awesome-copilot/java-junit)
  Source: github/awesome-copilot, 12.3K installs, 42K stars
  Value for this project: Covers your stack: JUnit 6, AssertJ, Surefire and
    JaCoCo. It tells the agent to keep existing conventions, so
    should_X_when_Y stays, and never to weaken a failing test. It also has a
    PIT mutation testing setup.
  ────────────────────────────────────────
  Skill: codebase-design (https://skills.sh/mattpocock/skills/codebase-design)
  Source: mattpocock/skills, 1.1M installs, 350K stars
  Value for this project: Architecture: helps you judge whether a small
    interface hides enough behaviour. Most useful for the open fifth operation
    (O15) and the final refactor pass.
  ────────────────────────────────────────
  Skill: java-docs (https://skills.sh/github/awesome-copilot/java-docs)
  Source: github/awesome-copilot, 11K installs
  Value for this project: Reviewer: Javadoc on ScoreBoard is where a library
    user looks for exceptions, ordering and thread safety. It tells the agent
    to document only verified behaviour.

  codebase-design says an interface with only one implementation is "just
  indirection", which challenges D16. A reviewer may ask the same, so make sure
  the README defends that choice.

  Considered and skipped

  - mattpocock/skills@tdd (1.4M installs): the closest call. It's good on
    avoiding tautological tests, but it moves refactoring out of the loop, which
    conflicts with D2.
  - decebals/claude-code-java (java-code-review, concurrency-review,
    test-quality):
    - The review skill suggests ConcurrentHashMap and Optional for "not found",
      against D14 and D13.
    - The concurrency one is mostly Spring and async, and its structured
      concurrency example uses an API that Java 25 replaced.
  - jabrena/plinth@125-java-concurrency: mostly thread pools and virtual
    threads, too much for one private lock.
  - public-api-design-review: for REST APIs only.
  - trailofbits/skills@mutation-testing: built around the mewt and muton tools,
    not PIT.
  - test-guard: sensible rules, but no Java reference, and it overlaps with
    java-junit.

  For reviewing each PR, the built-in /code-review is enough.

  Suggestions (your decision)

  1. Run PIT once before submission. JaCoCo shows that lines ran, while PIT
     shows whether your tests would catch a broken tie-break or score check. The
     skill's setup was verified on JDK 21, not 25, so it needs a trial run.
  2. Add "Javadoc on the public API" to the plan. It isn't mentioned now; D20
     only rules out the Javadoc JAR.

  Install

  These install globally, because a project install could add a skills-lock.json
  that your .gitignore doesn't cover.

  npx skills add github/awesome-copilot --skill java-junit java-docs -g -a
  claude-code -y

  npx skills add mattpocock/skills --skill codebase-design -g -a claude-code -y

  Want me to install these three skills globally?

❯ Update docs/plan.md and README.md (D16, D22):                                 
  - ScoreBoard becomes a sealed interface that permits only InMemoryScoreBoard, 
  with a static factory ScoreBoard.inMemory().                                  
  - InMemoryScoreBoard becomes a package-private final class.                   
  - Public API: ScoreBoard, Match, MatchNotFoundException,                      
  TeamAlreadyPlayingException.                                                  
  - Reasoning: the interface is the only public face; the implementation can    
  change without breaking callers; sealed prevents outside implementations, so  
  adding the fifth operation is not a breaking change. Rejected: public         
  interface plus public implementation (the interface only mirrors the class),  
  single class without an interface (extracting one later would break callers). 
  - Add this to AI.md "Corrections": the codebase-design skill flagged the      
  single-implementation interface; I kept the interface but made it sealed with 
  a hidden implementation.                                                      
    Show me the changes. Do not commit.                                         
  ⎿  3 skills available

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard; cat >
      <scratchpad>/edit.py <<'E'
      def sub(path, pairs):…)
  ⎿  diff --git a/AI.md b/AI.md
     index 1f6c543..f483809 100644
     --- a/AI.md
     … +106 lines (ctrl+o to expand)
  ⎿  Updated docs/plan.md +8 -4
      73  | D13 (from O6) | An operation on an unknown match throws `Matc
          hNotFoundException`, to avoid silent errors. |
      74  | D14 (from O7) | The scoreboard is thread-safe: every operatio
          n runs under one private lock. Rationale: checking whether a te
          am is playing and adding the match happen as one step, callers
          cannot lock the board from outside, and one lock is simple and
          correct at this scale. Alternatives: `synchronized` methods, wh
          ich lock on `this`, so external code could take the lock; `Conc
          urrentHashMap`, which cannot make the check and the add one ste
          p. |
      75  | D15 (from O16) | Updating a match with the same score is a no
          -op; the update is idempotent. |
      76 -| D16 (from O17) | One interface plus one in-memory implementat
         -ion. Rationale: the contract is separate from the storage, so t
         -he fifth operation or another implementation is easy to add. Al
         -ternative: a single class without an interface. `Match` is a re
         -cord: immutable, with `equals`/`hashCode` for free; changing th
         -e score creates a new object. Operations return this immutable 
         -`Match` snapshot. The summary is an unmodifiable list of matche
         -s, sorted on read. Rationale: with a handful of matches, O(n lo
         -g n) is negligible. Alternative: a sorted structure such as `Tr
         -eeSet`, which breaks when the score of a match already inside i
         -t changes. `toString()` uses an en dash, e.g. `Uruguay 6 – Ital
         -y 6`. The separator is defined once as a constant, so tests and
         - code cannot mix it up with a hyphen. |                        
      76 +| D16 (from O17) | `ScoreBoard` is a sealed interface that perm
         +its only `InMemoryScoreBoard`, a package-private final class. C
         +allers get a board from the static factory `ScoreBoard.inMemory
         +()`. Rationale: the interface is the only public face, so the i
         +mplementation can change without breaking callers; sealing prev
         +ents outside implementations, so adding the fifth operation is 
         +not a breaking change. Alternatives: a public interface plus a 
         +public implementation, where the interface only mirrors the cla
         +ss; a single class without an interface, where extracting one l
         +ater would break callers. `Match` is a record: immutable, with 
         +`equals`/`hashCode` for free; changing the score creates a new 
         +object. Operations return this immutable `Match` snapshot. The 
         +summary is an unmodifiable list of matches, sorted on read. Rat
         +ionale: with a handful of matches, O(n log n) is negligible. Al
         +ternative: a sorted structure such as `TreeSet`, which breaks w
         +hen the score of a match already inside it changes. `toString()
         +` uses an en dash, e.g. `Uruguay 6 – Italy 6`. The separator is
         + defined once as a constant, so tests and code cannot mix it up
         + with a hyphen. |                                              
      77  | D17 (from O8) | Sequence counter only, no `Clock` injection.
          Start time is not part of the requirements (see D4). |
      78  | D18 (from O11) | `only-script` wrapper pinned to a current Ma
          ven version, 3.10.3 for now. The Enforcer sets the minimum sepa
          rately (D8), which stays at 3.9. |
      79  | D19 (from O12) | No formatter or linter for now; `.editorconf
          ig` covers the basics. |
      80  | D20 (from O13) | Plain JAR only, no sources or Javadoc jars.
          |
      81  | D21 (from O14) | Rematches are allowed after a match has fini
          shed. A finished match leaves the board; the new one gets a new
           start number. |
      82 -| D22 (from O17) | Package `com.simplelibrary.scoreboard`. Type
         -s: `ScoreBoard`, `InMemoryScoreBoard`, `Match`, `MatchNotFoundE
         -xception`, `TeamAlreadyPlayingException`. |                    
      82 +| D22 (from O17) | Package `com.simplelibrary.scoreboard`. Publ
         +ic API: `ScoreBoard`, `Match`, `MatchNotFoundException`, `TeamA
         +lreadyPlayingException`. Package-private: `InMemoryScoreBoard` 
         +(D16). |                                                       
      83  | D23 (from O9) | Classpath only, no `module-info`; revisit if
          the library grows. |
      84  | — | Test naming convention: `should_X_when_Y`. |
      85 
      86  API shape (D11, D16, D22):
      87 
      88  ```java
      89 -public interface ScoreBoard { Match startMatch(String home, Str
         -ing away); /* ... */ }                                         
      90 -public final class InMemoryScoreBoard implements ScoreBoard { /
         -* ... */ }                                                     
      89 +public sealed interface ScoreBoard permits InMemoryScoreBoard {
      90 +    static ScoreBoard inMemory() { return new InMemoryScoreBoar
         +d(); }                                                         
      91 +    Match startMatch(String home, String away);                
      92 +    /* ... */                                                  
      93 +}                                                              
      94 +final class InMemoryScoreBoard implements ScoreBoard { /* ... *
         +/ }                                                            
      95  public class MatchNotFoundException extends IllegalStateExcepti
          on { /* ... */ }
      96  public class TeamAlreadyPlayingException extends IllegalStateEx
          ception { /* ... */ }
      97  ```
  ⎿  Updated README.md +3 -2
      37  | D13 | An unknown match throws `MatchNotFoundException` | No s
          ilent errors | Ignoring it; returning a boolean or `Optional` |
      38  | D15 | Updating to the same score changes nothing | Updates ar
          e idempotent | Throwing an error |
      39  | D16 | `Match` is a record; a score change creates a new objec
          t | Immutable, with `equals`/`hashCode` for free | – |
      40 -| D16 | One interface, one in-memory implementation | The contr
         -act is separate from the storage, so the fifth operation or ano
         -ther implementation is easy to add | A single class without an 
         -interface |                                                    
      40 +| D16 | `ScoreBoard` is a sealed interface; `ScoreBoard.inMemor
         +y()` creates the board and the implementation is hidden | The i
         +mplementation can change without breaking callers. No outside i
         +mplementations, so adding the fifth operation is not a breaking
         + change | Public interface plus public implementation (the inte
         +rface only mirrors the class); a single class without an interf
         +ace (extracting one later would break callers) |               
      41 +| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         +ion`, `TeamAlreadyPlayingException` | The interface is the only
         + public face of the board | Making `InMemoryScoreBoard` public 
         +|                                                              
      42  | D21 | Rematches are allowed | A finished match leaves the boa
          rd; the new one gets a new start number | Forbidding them |
      43 
      44  ## Trade-offs made
     ...
      50    - Null or blank names, or the same team on both sides, throw
          `IllegalArgumentException`.
      51    - Cost: `"Spain"` and `"spain"` are different teams.
      52    - Rejected: case-insensitive matching.
      52 -- **Thread-safe with one lock (D14).** `InMemoryScoreBoard` is 
         -thread-safe: every operation runs under one private lock, so ch
         -ecking whether a team is playing and adding the match happen as
         - one step. Simple and correct at this scale.                   
      53 +- **Thread-safe with one lock (D14).** The board is thread-safe
         +: every operation runs under one private lock, so checking whet
         +her a team is playing and adding the match happen as one step. 
         +Simple and correct at this scale.                              
      54    - Rejected: `synchronized` methods, because callers could loc
          k the board from outside.
      55    - Rejected: `ConcurrentHashMap`, because it cannot make the c
          heck and the add one step.
      56  - **The summary is sorted on every read (D16).** With a handful
           of matches, O(n log n) is negligible.
  ⎿  Updated AI.md +1
      68  | Wrapper version tied to the Enforcer minimum | The two are se
          t separately (D18) |
      69  | Pushing `main` after a commit | No push to `main` without ask
          ing me |
      70  | Smoke test that checks the Java version | A plain smoke test,
           `should_run_tests_when_build_starts` |
      71 +| The `codebase-design` skill flagged the interface with a sing
         +le implementation | Kept the interface, but made it sealed with
         + a hidden implementation (D16) |                               

⏺ The new D22 row landed above D21 in the README, so I'll fix the order and open
  the diff.

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard; python3 - <<'E'
      L=open('README.md',encoding='utf-8').read().split('\n')…)
  ⎿  diff --git a/README.md b/README.md
     index ced9f1e..9b37904 100644
     --- a/README.md
     … +35 lines (ctrl+o to expand)
  ⎿  Updated README.md +1 -1
      38  | D15 | Updating to the same score changes nothing | Updates ar
          e idempotent | Throwing an error |
      39  | D16 | `Match` is a record; a score change creates a new objec
          t | Immutable, with `equals`/`hashCode` for free | – |
      40  | D16 | `ScoreBoard` is a sealed interface; `ScoreBoard.inMemor
          y()` creates the board and the implementation is hidden | The i
          mplementation can change without breaking callers. No outside i
          mplementations, so adding the fifth operation is not a breaking
           change | Public interface plus public implementation (the inte
          rface only mirrors the class); a single class without an interf
          ace (extracting one later would break callers) |
      41 -| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         -ion`, `TeamAlreadyPlayingException` | The interface is the only
         - public face of the board | Making `InMemoryScoreBoard` public 
         -|                                                              
      41  | D21 | Rematches are allowed | A finished match leaves the boa
          rd; the new one gets a new start number | Forbidding them |
      42 +| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         +ion`, `TeamAlreadyPlayingException` | The interface is the only
         + public face of the board | Making `InMemoryScoreBoard` public 
         +|                                                              
      43 
      44  ## Trade-offs made
      45 

  Called ccd_view (ctrl+o to expand)

⏺ The plan, README and AI.md now describe the sealed ScoreBoard. Nothing is
  committed, and the uncommitted diff is open in the Changes pane.

  docs/plan.md
  - D16: ScoreBoard is a sealed interface that permits only InMemoryScoreBoard,
    a package-private final class. Callers get a board from
    ScoreBoard.inMemory(). Your reasoning and both rejected options replace the
    old text; the rest of D16 is unchanged.
  - D22: lists the four public types, with InMemoryScoreBoard marked
    package-private.
  - API shape: the code sample matches.

  README.md
  - The D16 row is rewritten, and there is a new D22 row for the public API.
  - The thread-safety note (D14) now says "The board" instead of
    InMemoryScoreBoard, because callers no longer see that class. You didn't ask
    for this one.

  AI.md
  - One new "Corrections" row, as you described.

  The JaCoCo rule in pom.xml needs no change, since the class name and package
  stay the same.

  Suggestions (not added)

  1. Record the cost of sealing. Users can't write their own fake ScoreBoard for
     their tests; they would use ScoreBoard.inMemory(). A reviewer may raise
     this, so it could go under "Trade-offs made".
  2. Decide what Match exposes. A public record has a public constructor and
     public accessors for every component. If the start number (D4) is stored in
     Match, it becomes part of the public API, and adding a component later
     would break callers who construct or deconstruct a Match. Keeping the
     number inside InMemoryScoreBoard avoids exposing it. This is best settled
     before step 2 of the roadmap.

  Should the start number stay inside InMemoryScoreBoard, so that Match doesn't
  expose it?

❯ Update with suggestions:                                                      
  Add the cost for D16: library users will not write their own implementation   
  of ScoreBoard, not even a test dummy. At present, the plan and README only    
  list the benefits.                                                            
  Line D22 in the README partly repeats D16, so it can be shortened to a list   
  of public types.                                                              

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard; cat >
      <scratchpad>/edit2.py <<'E'
      def sub(path, pairs):…)
  ⎿  diff --git a/README.md b/README.md
     index ced9f1e..859c8de 100644
     --- a/README.md
     … +38 lines (ctrl+o to expand)
  ⎿  Updated docs/plan.md +1 -1
      73  | D13 (from O6) | An operation on an unknown match throws `Matc
          hNotFoundException`, to avoid silent errors. |
      74  | D14 (from O7) | The scoreboard is thread-safe: every operatio
          n runs under one private lock. Rationale: checking whether a te
          am is playing and adding the match happen as one step, callers
          cannot lock the board from outside, and one lock is simple and
          correct at this scale. Alternatives: `synchronized` methods, wh
          ich lock on `this`, so external code could take the lock; `Conc
          urrentHashMap`, which cannot make the check and the add one ste
          p. |
      75  | D15 (from O16) | Updating a match with the same score is a no
          -op; the update is idempotent. |
      76 -| D16 (from O17) | `ScoreBoard` is a sealed interface that perm
         -its only `InMemoryScoreBoard`, a package-private final class. C
         -allers get a board from the static factory `ScoreBoard.inMemory
         -()`. Rationale: the interface is the only public face, so the i
         -mplementation can change without breaking callers; sealing prev
         -ents outside implementations, so adding the fifth operation is 
         -not a breaking change. Alternatives: a public interface plus a 
         -public implementation, where the interface only mirrors the cla
         -ss; a single class without an interface, where extracting one l
         -ater would break callers. `Match` is a record: immutable, with 
         -`equals`/`hashCode` for free; changing the score creates a new 
         -object. Operations return this immutable `Match` snapshot. The 
         -summary is an unmodifiable list of matches, sorted on read. Rat
         -ionale: with a handful of matches, O(n log n) is negligible. Al
         -ternative: a sorted structure such as `TreeSet`, which breaks w
         -hen the score of a match already inside it changes. `toString()
         -` uses an en dash, e.g. `Uruguay 6 – Italy 6`. The separator is
         - defined once as a constant, so tests and code cannot mix it up
         - with a hyphen. |                                              
      76 +| D16 (from O17) | `ScoreBoard` is a sealed interface that perm
         +its only `InMemoryScoreBoard`, a package-private final class. C
         +allers get a board from the static factory `ScoreBoard.inMemory
         +()`. Rationale: the interface is the only public face, so the i
         +mplementation can change without breaking callers; sealing prev
         +ents outside implementations, so adding the fifth operation is 
         +not a breaking change. Cost: library users cannot write their o
         +wn implementation of `ScoreBoard`, not even a test dummy. Alter
         +natives: a public interface plus a public implementation, where
         + the interface only mirrors the class; a single class without a
         +n interface, where extracting one later would break callers. `M
         +atch` is a record: immutable, with `equals`/`hashCode` for free
         +; changing the score creates a new object. Operations return th
         +is immutable `Match` snapshot. The summary is an unmodifiable l
         +ist of matches, sorted on read. Rationale: with a handful of ma
         +tches, O(n log n) is negligible. Alternative: a sorted structur
         +e such as `TreeSet`, which breaks when the score of a match alr
         +eady inside it changes. `toString()` uses an en dash, e.g. `Uru
         +guay 6 – Italy 6`. The separator is defined once as a constant,
         + so tests and code cannot mix it up with a hyphen. |           
      77  | D17 (from O8) | Sequence counter only, no `Clock` injection.
          Start time is not part of the requirements (see D4). |
      78  | D18 (from O11) | `only-script` wrapper pinned to a current Ma
          ven version, 3.10.3 for now. The Enforcer sets the minimum sepa
          rately (D8), which stays at 3.9. |
      79  | D19 (from O12) | No formatter or linter for now; `.editorconf
          ig` covers the basics. |
  ⎿  Updated README.md +3 -1
      39  | D16 | `Match` is a record; a score change creates a new objec
          t | Immutable, with `equals`/`hashCode` for free | – |
      40  | D16 | `ScoreBoard` is a sealed interface; `ScoreBoard.inMemor
          y()` creates the board and the implementation is hidden | The i
          mplementation can change without breaking callers. No outside i
          mplementations, so adding the fifth operation is not a breaking
           change | Public interface plus public implementation (the inte
          rface only mirrors the class); a single class without an interf
          ace (extracting one later would break callers) |
      41  | D21 | Rematches are allowed | A finished match leaves the boa
          rd; the new one gets a new start number | Forbidding them |
      42 -| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         -ion`, `TeamAlreadyPlayingException` | The interface is the only
         - public face of the board | Making `InMemoryScoreBoard` public 
         -|                                                              
      42 +| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         +ion`, `TeamAlreadyPlayingException` | See D16 | – |            
      43 
      44  ## Trade-offs made
      45 
     ...
      53  - **Thread-safe with one lock (D14).** The board is thread-safe
          : every operation runs under one private lock, so checking whet
          her a team is playing and adding the match happen as one step.
          Simple and correct at this scale.
      54    - Rejected: `synchronized` methods, because callers could loc
          k the board from outside.
      55    - Rejected: `ConcurrentHashMap`, because it cannot make the c
          heck and the add one step.
      56 +- **`ScoreBoard` is sealed (D16).** The implementation stays hi
         +dden, and new operations do not break callers.                 
      57 +  - Cost: library users cannot write their own implementation, 
         +not even a test dummy.                                         
      58  - **The summary is sorted on every read (D16).** With a handful
           of matches, O(n log n) is negligible.
      59    - Rejected: a sorted structure such as `TreeSet`. It breaks w
          hen the score of a match already inside it changes.
      60 

⏺ Both suggestions are in, and nothing is committed.

  - D16 cost: docs/plan.md now says, right after the benefits, that library
    users cannot write their own implementation of ScoreBoard, not even a test
    dummy. In README.md the same cost is a new "ScoreBoard is sealed (D16)"
    entry under "Trade-offs made", in the same "Cost:" format as the names
    entry.
  - D22 in the README: the row now only lists the four public types. Its "Why"
    column says "See D16", and "Rejected" is a dash. D22 in the plan is
    unchanged.

  The plan still doesn't say where the start number (D4) is stored. That needs
  your decision before roadmap step 2, because putting it in Match would make it
  public.

❯ Regarding the Match and D4 Update it saying that "The start number is stored  
  in a private entry inside InMemoryScoreBoard, next to the Match, it is not    
  part of the public API. Alternative: a component of Match, which would expose 
  it through the accessor, the constructor and equals."                         
                                                                                
  It would be the private record in InMemoryScoreBoard, e.g. Entry(Match match, 
  long startNumber)                                                             
  Match contains only the teams and the score; the number remains hidden        
  One more small type. when updating the score, the number must be preserved.   
                                                                                
  Something like private record.                                                
                                                                                
  public record Match(String home, String away, int homeScore, int awayScore)   
  {}                                                                            
                                                                                
  final class InMemoryScoreBoard implements ScoreBoard {                        
                                                                                
      private record Entry(Match match, long startNumber) {                     
          int total() { return match.homeScore() + match.awayScore(); }         
          Entry with(Match updated) { return new Entry(updated, startNumber); } 
      }                                                                         
                                                                                
      private static final Comparator<Entry> SUMMARY_ORDER =                    
              Comparator.comparingInt(Entry::total)                             
                      .thenComparingLong(Entry::startNumber)                    
                      .reversed();                                              
                                                                                
      private final List<Entry> entries = new ArrayList<>();                    
      private long nextStartNumber;                                             
                                                                                
      // start:   entries.add(new Entry(match, nextStartNumber++));             
      // update:  entries.set(i, entries.get(i).with(updated));                 
      // summary:                                                               
  entries.stream().sorted(SUMMARY_ORDER).map(Entry::match).toList();            
  }                                                                             

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard; cat >
      <scratchpad>/edit3.py <<'E'
      def sub(path, pairs):…)
  ⎿  64:| D4 | Start order comes from a monotonic sequence counter, not the
      clock. Rationale: two starts in the same millisecond would give a ran
     dom order and unstable tests. Alternative: injectable `Clock`/`Instant
     … +31 lines (ctrl+o to expand)
  ⎿  Updated docs/plan.md +7 -3
      61  | D1 | Java 25 LTS + Maven Wrapper. |
      62  | D2 | TDD (Red, Green, Refactor). Commit per Green (test + imp
          lementation together) and per Refactor; never per Red, so `main
          ` always builds. Trade-off: Red steps are not visible in histor
          y, and the history only stays meaningful if squash merges are a
          voided (see D7). The fifth operation lands as one `feat` commit
           (tests + implementation together, one Green), on its own branc
          h and pull request; any refactor is a separate commit. |
      63  | D3 | No runtime dependencies; test-only JUnit 6 + AssertJ. Ja
          CoCo coverage: 80% for the entire project, 90% for the core cla
          sses `InMemoryScoreBoard` and `Match`. Both thresholds apply to
           the LINE and the BRANCH counter. |
      64 -| D4 | Start order comes from a monotonic sequence counter, not
         - the clock. Rationale: two starts in the same millisecond would
         - give a random order and unstable tests. Alternative: injectabl
         -e `Clock`/`Instant`. To be included in "Trade-offs made" in `RE
         -ADME.md`. |                                                    
      64 +| D4 | Start order comes from a monotonic sequence counter, not
         + the clock. Rationale: two starts in the same millisecond would
         + give a random order and unstable tests. Alternative: injectabl
         +e `Clock`/`Instant`. To be included in "Trade-offs made" in `RE
         +ADME.md`. The start number is stored in a private entry inside 
         +`InMemoryScoreBoard`, next to the `Match`; it is not part of th
         +e public API. Updating the score preserves it. Alternative: a c
         +omponent of `Match`, which would expose it through the accessor
         +, the constructor and `equals`. |                              
      65  | D5 | Summary returns an immutable snapshot. Rationale: the ca
          ller cannot corrupt the board's state, and later changes do not
           affect a list already returned. Alternative: a live view or a
          defensive copy of mutable objects. |
      66  | D6 | Test stack: JUnit 6 + AssertJ, run by Maven Surefire. |
      67  | D7 | Changes reach `main` via pull requests, no squash merges
           (see D2). As of 2026-12-16, the squash ban is enforced in the
          GitHub repository settings: merge commits are enabled and squas
          h merging is disabled (`gh repo edit --enable-merge-commit --en
          able-squash-merge=false`). |
     ...
      83  | D23 (from O9) | Classpath only, no `module-info`; revisit if
          the library grows. |
      84  | — | Test naming convention: `should_X_when_Y`. |
      85 
      86 -API shape (D11, D16, D22):                                     
      86 +API shape (D4, D11, D16, D22):                                 
      87 
      88  ```java
      89  public sealed interface ScoreBoard permits InMemoryScoreBoard {
     ...
       91      Match startMatch(String home, String away);
       92      /* ... */
       93  }
       94 -final class InMemoryScoreBoard implements ScoreBoard { /* ... 
          -*/ }                                                          
       94 +public record Match(String home, String away, int homeScore, i
          +nt awayScore) { /* ... */ }                                   
       95 +final class InMemoryScoreBoard implements ScoreBoard {        
       96 +    private record Entry(Match match, long startNumber) { /* .
          +.. */ }                                                       
       97 +    /* ... */                                                 
       98 +}                                                             
       99  public class MatchNotFoundException extends IllegalStateExcept
           ion { /* ... */ }
      100  public class TeamAlreadyPlayingException extends IllegalStateE
           xception { /* ... */ }
      101  ```
  ⎿  Updated README.md +1
      46  - **Counter instead of a clock (D4, D17).** Two starts in the s
          ame millisecond still have a clear order, and tests stay stable
          .
      47    - Cost: no start time is stored.
      48    - Rejected: an injectable `Clock`.
      49 +  - The start number stays inside the board and survives score 
         +updates. Rejected: a component of `Match`, which would expose i
         +t through the accessor, the constructor and `equals`.          
      50  - **Names are stripped but case-sensitive (D11).** `" Spain"` a
          nd `"Spain"` cannot become two teams by accident, and the keys
          stay simple.
      51    - Null or blank names, or the same team on both sides, throw
          `IllegalArgumentException`.
      52    - Cost: `"Spain"` and `"spain"` are different teams.

⏺ D4 now says where the start number lives, and nothing is committed.

  - docs/plan.md, D4: your wording is in, plus "Updating the score preserves
    it."
  - docs/plan.md, API shape: it now shows Match(String home, String away, int 
    homeScore, int awayScore) and the private Entry(Match match, long 
    startNumber) inside InMemoryScoreBoard.
  - README.md: the "Counter instead of a clock" trade-off has one new line with
    the same decision and the rejected alternative.

  Your sketch fits the decisions: reversing the whole comparator puts the
  highest total first, then the latest start, and with() keeps the number on
  update. I left the comparator and with() out of the plan, so they can come
  from the ordering and tie-break tests.

  Suggestion: one missing test. No test in the roadmap would reliably catch an
  update that changes the start number. The acceptance scenario could pass by
  luck if its scores are updated in the same order the matches started. I
  suggest this for step 6:

  should_keep_start_order_when_scores_are_updated_in_different_order (D4): start
  A, then B, update B first and then A to the same total, and expect B on top.

  Should I add that test to step 6 in the plan and the QA checklist?

❯ Add the mentioned test  to step 6 in the plan and the QA-checklist            

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard; python3 - <<'E'
      t='`should_keep_start_order_when_scores_are_updated_in_different_order`'…)
  ⎿  docs/plan.md:169:**6. Tie-break**
     docs/plan.md-170-- `should_put_latest_started_first_when_totals_equal`
      (D4)
     … +18 lines (ctrl+o to expand)
  ⎿  Updated docs/plan.md +2
      169  **6. Tie-break**
      170  - `should_put_latest_started_first_when_totals_equal` (D4)
      171  - `should_rank_rematch_as_latest_when_totals_equal` (D21)
      172 +- `should_keep_start_order_when_scores_are_updated_in_differen
          +t_order` (D4): start A, then B;                               
      173 +  update B first, then A to the same total; B stays on top.   
      174 
      175  **7. Acceptance**
      176  - The five-match scenario from section 2.
  ⎿  Updated docs/QA-checklist.md +1
      38  - [ ] **6. Tie-break**
      39    - [ ] `should_put_latest_started_first_when_totals_equal`
      40    - [ ] `should_rank_rematch_as_latest_when_totals_equal`
      41 +  - [ ] `should_keep_start_order_when_scores_are_updated_in_dif
         +ferent_order`                                                  
      42  - [ ] **7. Acceptance**: the five-match scenario from section 2
           of the plan
      43  - [ ] **8. Snapshot immutability**
      44    - [ ] `should_throw_when_caller_modifies_summary`

⏺ I added should_keep_start_order_when_scores_are_updated_in_different_order to
  step 6 in docs/plan.md and as an unchecked box in docs/QA-checklist.md. The
  plan entry also includes the scenario: start A, then B; update B first, then A
  to the same total; B stays on top.

  This test may pass as soon as it's written. If the step 3 update already
  preserves the start number, there will be no real Red. In that case I'd show
  you that it fails when the number is deliberately changed on update, then
  restore the code.

  Four files are now uncommitted: the plan, the checklist, README.md and AI.md.
  They're a design change, separate from the bootstrap work on the current
  branch, so I'd put them on their own branch with this message: docs(plan): 
  seal ScoreBoard and hide the start number.

  Should I create the branch docs/sealed-scoreboard from the current one and
  commit these four files there, without pushing?