# repo for os project 2 (concurrent job processing)

## part one: config contract
- config.txt: 
    - should ignore lines starting with # and empty lines
    - seed=7 for now

- ux:
    - command-line option menu: user should be able to select cv or sem

- placing config in its own directory: config/
- will use config/ for future alternate/test configs, so made it for better organization

- Config.java:
    - keys and their range is placed in a java dictionary (java.util.Map), might change it to regular list though
    - need to make sure the keys are in a valid range
    - we check each line if it's blank first, then if it's a valid key=value pair, then if it is a known key, then if it is a valid integer, then if it falls in the specified range
    - if key is missing we log it

- update:
    - now Config.java ignores blank lins and lines that start with #
    - rejects missing keys, unknown keys, duplicate keys, noninteger values, out of rang evalues, and if called with no workers
    - fix toString pls

## part two: job workload
- jobs: 1 to jobs
- Producer p owns jobs
    - p ows jobs p+1, then p+1+number of producers, then p+1+2*number of producers, etc.
- Consumer takes one job at a given time. then removes it, lets go of the lock, sleeps depending on delay_ms, then finalizes/computes result, then announces when done, then repeats

JobRecord.java, Workload.java
    
## part free: smoke test
- here we gotta show we can start 2 threads and wait for the 2 threads to finish
- also need to force a race condition just like the slides (shared counter but didn't read-modify-write)
- then do a corrected version of ^ where we do an atomic operation (just wrap the operations in a single functon probs)

## verbatim

### Project 2 Concurrent Job Processing

*Dr. Roya Hosseini | Individual project | 100 points*

Build a real multithreaded program in which producers place jobs into a bounded FIFO queue and consumers remove and process them. Implement the queue twice: with a mutex and condition variables, and with semaphores and a mutex. This project uses concurrent execution, not a scheduling simulation.

#### What you will submit

- A controlled race experiment and its mutex repair.

- Both queue modes, using the same workload and your own queue synchronization.

- An independently runnable checker that verifies saved event traces.

- Required test evidence, two debugging investigations, and a report.

#### Development environment

Use ONE language for every assessed program, including the checker. Choose an option below. Configuration files, CSV files, README, and reports are supporting documents, not additional programming languages.

| Language | Required support |
| --- | --- |
| C | C11 or later on Linux, with POSIX threads and semaphores. |
| C++ | C++20 with standard threads, mutexes, condition variables, atomics, and semaphores. |
| Java | JDK 17 or later, with the required standard concurrency APIs. |
You may use your own development environment. No separate course environment download or instructor-provided virtual machine is required. Confirm that your toolchain supports all required features before choosing a language. Record your operating system, exact compiler or JDK version, and complete build and run instructions in README.txt.

#### What is provided and what you create

This document provides the specification and test inputs. There is no starter code or dataset to download. Write your own programs, create your own configuration files, and generate job data using the formulas in Section 2. Section 11 lists the relevant thread APIs.

#### Schedule and first steps

Submit the complete project once, as one ZIP file through iCollege, by the final Project 2 deadline posted there. No intermediate uploads are required. Plan for approximately 24-32 hours, depending on experience. Both course sections complete the same 100-point requirements.

Work in this order: setup and design; controlled race and repair; CV queue; semaphore queue; checker; tests; final package. Use seed=7 until your individual seed is supplied through iCollege. The race may be a separate program or a mode of your main program. The checker must be independently runnable. Choose your executable names and document how to run every component in README.txt.

### 1 Configuration and program interfaces

Your queue program reads a plain-text configuration file. Select mode=cv or mode=sem separately through a command-line option or menu; do not add mode to the file. Document your commands or menu selections in README.txt.

#### Configuration contract

Accept exactly these six keys, one key=value pair per line, in any order. Ignore blank lines and lines beginning with #. Before starting workers, reject missing, unknown, or duplicate keys, noninteger values, and out-of-range values with a clear error.

| Key | Allowed range | Public value |
| --- | --- | --- |
| seed | 0-9999 | 7 |
| jobs | 0-10000 | 6 |
| producers | 1-8 | 2 |
| consumers | 1-8 | 2 |
| capacity | 1-64 | 2 |
| delay_ms | 0-10 | 0 |
Create the public configuration file yourself with this content:

```text
seed=7
jobs=6
producers=2
consumers=2
capacity=2
delay_ms=0
```

Your instructor will assign an individual seed in iCollege by Day 7. Use seed=7 until then. Accept every valid seed and configuration. The public test always uses 7. The race experiment does not use this configuration; the checker receives a saved configuration and trace.

### 2 Job workload

Real job IDs are the integers 1 through jobs. Number producers from 0. Producer p creates IDs p+1, p+1+producers, and so on, stopping at jobs. Each real job belongs to exactly one producer. payload = (37*j + 11*seed) mod 1000 units = 1 + ((j + seed) mod 5) result = payload*units + j

Each consumer handles one job at a time. Remove a job, release queue protection, sleep for units*delay_ms milliseconds when delay_ms > 0, compute its result, and record DONE before taking another record. The delay models processing; never use it for synchronization. FIFO constrains dequeue order, not completion order. A FIFO work queue holds job records, not waiting threads. Condition variables and semaphores may maintain separate internal queues of waiting threads.

### 3 Smoke test and controlled race

#### Thread smoke test

Before implementing the queue, start two workers and have each print its identifier once. Join both workers, then print a final main-thread message. Worker print order may vary; the final main message must follow both workers finishing. Save source, build and run commands, and actual output for Day 7.

#### Controlled race input

Use two worker threads and an atomic shared integer counter initially 0. Each worker increments once by performing a separate read into a private temporary, local addition, and write back. Atomic individual reads and writes keep the experiment defined in C, C++, and Java.

#### Force the lost update

Use a barrier or explicit synchronized handshakes to ensure that both workers read 0 before either writes. Then allow both to write their locally computed value. The final counter must be 1 after both workers are joined. Do not rely on sleep, CPU speed, repeated lucky runs, or an atomic increment operation. In C and C++, relaxed atomic counter loads and stores are sufficient when the gates themselves are correctly synchronized. Use the appropriate synchronization primitives for those gates.

#### Repair the increment

In a second version, protect the entire read-modify-write sequence with one shared mutex. Each worker still increments once. The final counter must be 2 after both joins. You may retain atomic accesses, but the mutex protects the compound operation. Do not retain a two-worker barrier inside the mutex-protected increment.

#### Required race outputs

- Source for the forced and repaired versions, with build and run instructions.

- A numbered trace of the forced execution showing each worker, each read and write, private values, and the final counter; also preserve the repaired execution output.

- An explanation of why the forced result is guaranteed, why atomic loads and stores did not make the full increment atomic, and why a barrier inside the locked increment could deadlock. Identify the gates and locks in your source. Save this read/write trace separately from events.csv. The queue CSV contract and independent checker in Sections 5 and 6 apply only to CV and semaphore queue executions.

#### Day 7 design and hand trace

Submit a one-page design describing your chosen language and environment, thread roles, queue representation, put/get operations, waiting predicates, invariants, and shutdown plan. Include your current seed and a six-event hand trace of a possible queue execution. The hand trace is an excerpt, not a complete execution. State its configuration, initial queue contents, and initial occupancy. Show the actor, event, job ID, resulting queue contents, and occupancy for each of six events. Use the queue event meanings in Section 5. It need not include shutdown or pass the complete-trace checker. The required invariants include 0 <= occupancy <= capacity, occupancy equal to the number of queued records, FIFO removal, and exactly-once processing of real jobs.

### 4 Queue synchronization and shutdown

#### Shared implementation rules

You may use standard threads, mutexes, condition variables, semaphores, atomics, and ordinary containers. Implement queue synchronization yourself behind put/get operations or equivalent protected methods. Do not use a built-in blocking queue, executor, thread pool, synchronized collection, custom spinlock, custom semaphore internals, or one global lock around the entire workload. Use one queue mutex to protect queue state, occupancy, event-log bookkeeping, and shared statistics updates. Keep locked work short. Job processing and artificial delays must occur outside the queue mutex. All accesses to the shared queue must follow its protection rule.

#### Condition variable mode

Use the queue mutex with two condition variables, not_empty and not_full. A producer waits in a while loop while occupancy == capacity. A consumer waits in a while loop while occupancy == 0. Each wait releases and later reacquires the same queue mutex. Change the queue state and notify the relevant condition while holding that mutex, then unlock. Recheck the predicate after every wakeup. The consumer predicate is occupancy > 0; the producer predicate is occupancy < capacity. Explain how this monitor-style design preserves occupancy bounds and FIFO order.

#### Semaphore mode

Use the same workload, FIFO behavior, event format, and summary fields. Initialize empty=capacity and full=0. A producer acquires an empty permit before acquiring the queue mutex. A consumer acquires a full permit before acquiring that mutex. Protect the actual queue and event log with the mutex. Release the mutex before supplying the corresponding full or empty permit. Permits represent availability, not resource identities. Counts may temporarily differ from physical occupancy when a thread has reserved a permit. Do not require empty+full=capacity at every intermediate instruction. Physical occupancy must always stay between 0 and capacity.

#### Shutdown in both modes

- Start all consumers and producers before waiting for any producer to finish.

- The coordinating main thread joins all producers. It then inserts one STOP record per consumer using the same capacity-limited put operation. Give STOP records distinct IDs STOP1 through STOPC, where C is the consumer count.

- A consumer removes records using ordinary get. After removing STOP, it records STOP_GET and exits. Main joins all consumers before reading the final summary. STOP occupies a slot and follows the same FIFO, locking, waiting, and permit rules as a real job. It contributes nothing to real-job counts or result_sum. Never stop a consumer merely because the queue is empty. STOP records enter only after all real jobs have been enqueued; earlier jobs may still be processing. Handle jobs=0, consumers greater than jobs, and producers greater than jobs. Every started thread must terminate and be joined. Explain exactly-once work and eventual termination, assuming workers continue to be scheduled and operations finish. Check thread and synchronization return values or exceptions; document your interruption policy where applicable.

### 5 Queue traces and summary output

#### CSV format

Each queue run writes events.csv with this exact header: seq,actor,event,job_id,occupancy,result

Sequence numbers start at 1 and increase by 1 in protected-event order. Actors are P0 through P(P-1), C0 through C(C-1), and MAIN. Here P and C are the configured producer and consumer counts.

| Event | Actor | job_id | Occupancy recorded | result |
| --- | --- | --- | --- | --- |
| ENQ | Producer | Real job ID | After insertion | - |
| DEQ | Consumer | Real job ID | After removal | - |
| DONE | Consumer | Real job ID | Current occupancy | Computed integer |
| STOP_ENQ | MAIN | STOP1 ... STOPC | After insertion | - |
| STOP_GET | Consumer | STOP1 ... STOPC | After removal | - |
Record queue changes under the queue mutex, after the change. Record DONE under that mutex after processing; it does not change occupancy. Include STOP in occupancy, not permit counts. A consumer records DONE before its next DEQ or STOP_GET. Either collect events in memory under the mutex and write after all joins, or serialize file writes under the mutex. Never sort events afterward.

#### Summary fields

After all consumer joins, print these seven labeled fields. Exact spacing and line layout are your choice.

| Field | Meaning |
| --- | --- |
| jobs | Configured number of real jobs. |
| produced | Number of real jobs enqueued. |
| dequeued | Number of real jobs removed. |
| completed | Number of real jobs with DONE. |
| result_sum | Sum of results for completed real jobs. |
| max_occupancy | Largest queue occupancy, including STOP records. |
| elapsed_ms | Elapsed milliseconds from before starting workers through all joins. |
Counts and result_sum exclude STOP. Measure elapsed time; there is no speed threshold. Preserve each run's summary alongside its saved trace.

#### Public case expected output

For the public configuration in Section 1, both modes must report jobs=produced=dequeued=completed=6 and result_sum=3852. Results for IDs 1-6 are 457, 757, 191, 454, 791, and 1202. Trace order, max_occupancy, and elapsed_ms may vary within the required bounds.

### 6 Independent trace checker

#### Inputs and verdict

Write a separate checker in the same chosen language. It receives only a saved six-key configuration and one events.csv file. It must not inspect the live queue, call the queue implementation to obtain state, or depend on an execution remaining in memory. For a valid complete trace, print PASS with totals and exit with status 0. For an invalid trace, print FAIL with an event number, or EOF for a missing final event or incomplete execution, a reason, and a nonzero exit status. Your diagnostic wording may vary.

#### Required checks

- Validate the configuration. Reject malformed CSV headers and rows, unknown events, invalid fields, and invalid actors. Require consecutive sequence numbers starting at 1.

- Allow real job IDs only from 1 through jobs. Verify producer ownership using the producer-ID rule in Section 2. Only producers emit ENQ; only consumers emit DEQ, DONE, and STOP_GET; only MAIN emits STOP_ENQ.

- Replay a FIFO queue. ENQ and STOP_ENQ append records. DEQ and STOP_GET must remove the head record. Verify the recorded occupancy after every event and enforce bounds 0 through capacity. DONE leaves queue occupancy unchanged.

- Require exactly one ENQ, one DEQ, and one DONE per real job. DONE must name the consumer and job currently being processed, and its result must match the formula. A consumer must finish its current job before taking another record. Different consumers may complete in any order.

- Require exactly C unique STOP IDs, STOP1 through STOPC, enqueued by MAIN. All real ENQ events must precede the first STOP_ENQ. Each consumer removes exactly one STOP and has no later events.

- At EOF, require an empty queue, no unfinished consumer job, all real jobs completed exactly once, all consumers stopped, and the correct result_sum. For a valid trace, report totals sufficient to show the real-job accounting and result_sum. A complete valid execution contains 3*jobs + 2*consumers events. This count is a useful check but does not replace the checks above.

#### What a passing trace establishes

A valid trace supports conclusions about the recorded execution. It does not prove that the implementation is correct under every possible schedule. Separately explain why the locking, waiting, permit, and shutdown rules preserve the invariants.

#### Keep the evidence independent

Run the checker on every required valid test trace. Preserve the input configuration, original CSV, queue summary, checker output, and checker exit status. Use actual executions; do not fabricate traces, repair failing traces by editing them into valid ones, or substitute screenshots for raw files. The two deliberately corrupted trace copies in Section 7 are separate negative tests. Label them clearly and preserve their unmodified source trace.

### 7 Required test matrix

Use your assigned seed except in the public case. Until a seed is supplied, use 7. Run every valid case in BOTH modes and check every trace. For cases below that do not specify seed, keep your current seed; all six configuration keys must still appear in each file.

| Test | Configuration or purpose |
| --- | --- |
| Public case | seed=7, jobs=6, producers=2, consumers=2, capacity=2, delay_ms=0. |
| Tiny buffer | jobs=12, producers=3, consumers=2, capacity=1, delay_ms=1. |
| No work | jobs=0, producers=2, consumers=4, capacity=1, delay_ms=0. |
| Few jobs | jobs=2, producers=4, consumers=5, capacity=1, delay_ms=0. |
| Personal workload | jobs=120+(seed mod 31); producers=2+(seed mod 3); consumers=2+((seed div 3) mod 3); capacity=1+(seed mod 4); delay_ms=1. `div` means integer division. |
| Stress | jobs=2000, producers=8, consumers=8, capacity=3, delay_ms=0. Repeat five times per mode. |
| Invalid input | Four separate files: one missing a key, one with a duplicate key, one with an invalid integer, and one with capacity=0. Reject before starting workers. |

#### Expected outcomes

Each valid run must terminate, pass the checker, and have produced=dequeued=completed=jobs with the formula-derived result_sum. The no-work case has all real-job counts and result_sum equal to 0, but still enqueues and removes four STOP records. Compare correctness rather than expecting identical event order or timings across runs.

#### Two corrupted trace tests

- Make a copy of a valid trace and insert a duplicate ENQ for a real job. Renumber seq consecutively so the test does not fail merely because of numbering. Preserve the original trace.

- Make another copy of a valid trace and change one DONE result to an incorrect integer. Preserve the original trace. Show that both copies fail and explain the intended corruption. If the duplicate-ENQ copy violates several rules, a correct checker may report another genuine violation first. Identify what it detected; no fixed validation order or exact diagnostic wording is required.

#### Save every run separately

Do not overwrite earlier events.csv files. Use a separate folder for each mode, case, and stress repetition. For example, traces/cv/stress/run1/ through run5/, with corresponding folders under traces/sem/. Each folder must preserve the configuration used, original events.csv, summary output, checker output, and exit status. File names other than events.csv are your choice; explain them in README.txt. Save the four invalid files and their rejection output as well. Do not include the invalid-input or corrupted-trace cases among successful valid runs.

### 8 Development evidence and investigations

Submit one complete ZIP file through iCollege by the final Project 2 deadline posted there. There are no intermediate submissions or upload deadlines. Include the following evidence in the final ZIP:

- One-page design, chosen language and environment, seed, invariants, and a six-event hand-trace excerpt.

- Smoke-test source, build/run commands, and actual output.

- Controlled race and repair evidence, both completed queue modes, the independent checker, and required test results.

- Two documented debugging investigations, as described below.

#### Two documented debugging investigations

For each investigation, include:

- The actual symptom, failed test, or observed hang, with the input and output or other evidence.

- A source excerpt from before the change and your hypothesis about the cause.

- The change you made and a rerun showing its outcome. Use an actual defect when available. If your program has no suitable defect, deliberately introduce a controlled mutation in a separate copy and label it as intentional. For example, omit the return of an empty permit. Run a possible hang with an external timeout, preserve the evidence, and then revert the mutation. Never describe an intentionally introduced defect as accidental.

#### Progress records

Include local Git history or dated source archives in the final package. These records support your explanation of development; they are not proof of authorship. Do not invent earlier progress, outputs, debugging results, or timestamps. Report technical problems promptly. Reporting a problem does not itself grant an extension or make a late submission acceptable. Allow time to test, package, upload, and verify your work.

#### Final implementation and investigation evidence

Your final src/ and checker/ folders contain the completed versions. Keep before-and-after investigation excerpts and mutation copies clearly separated from the final working implementation.

### 9 Final submission and report

#### ZIP structure

Submit LastName_FirstName_Project2.zip ONCE through iCollege by the final Project 2 deadline posted there. Include the items below. Do not include compiled binaries or private student IDs.

| Item | Contents |
| --- | --- |
| src/ | Final race experiment and both queue modes, plus any build files. |
| checker/ | Final independently runnable checker source and any build files. |
| config/ | Saved valid and invalid test configurations. |
| traces/ | Raw traces organized by mode and test, including five stress runs per mode, summaries, checker verdicts and exit statuses, invalid-input output, and clearly labeled corrupted copies. |
| evidence/ | Design, Git history or dated archives, smoke-test and race outputs, hand trace, and two investigations. |
| README.txt | Environment, exact build/run/checker/test instructions, file organization, and limitations. |
| report.pdf | Your 4-6 page report, excluding evidence appendices. |
| AI_USE.txt | Required assistance disclosure, including a no-AI statement when applicable. |

If a configuration is stored with its run as well as in config/, keep the copies consistent. State where to find each test and its evidence. You may organize subfolders as needed.

#### README requirements

Identify your operating system and exact compiler or JDK version. Give complete instructions for a clean build, forced and repaired race, both queue modes, checker invocation, and required tests. Explain any menu selections, output locations, timeout commands used for investigations, and known limitations. Do not assume that a grader has your IDE project or prebuilt files.

#### Report requirements

- Explain the controlled race, both queue protocols, shutdown, and checker design.

- Analyze one actual queue trace and connect it to source-line references.

- Compare both modes using measured totals and timing. Do not claim that one is universally faster.

- Explain at least one conclusion that passing your tests does not prove. Keep raw configurations, traces, and execution evidence in the package; screenshots alone are insufficient. The 4- 6 page limit applies to the report body, excluding evidence appendices.

#### Verify before uploading

Extract the ZIP into a new folder. Using only README instructions, build from source, run both modes, and check the traces. Verify worker termination, public and personal results, rejection of corrupted traces, and the seed recorded in your evidence. Complete and verify the iCollege submission before the deadline.

### 10 Policies and grading

#### Individual work and assistance

Independently design, implement, test, and document your solution. No group submissions, unauthorized collaboration, or sharing assessed code, reports, traces, output, or solutions with classmates.

AI is allowed only for concept explanations and debugging. Do not submit an AI-generated complete solution or final assessed explanation. AI_USE.txt must state no AI use, or list tools, task-relevant prompts and responses, affected files, and what you independently tested or changed. Redact credentials and unrelated private content. Cite external code and documentation; citation does not authorize prohibited assistance.

Confirmed cheating, plagiarism, fabricated evidence, unauthorized collaboration, or prohibited AI use results in zero for the entire project under course and university procedures. An AI-detector score alone does not establish misconduct.

#### Deadlines and grade inquiries

Late submissions are not accepted; no project extensions will be granted. Please do not request an extension. Complete the submission process; uploading alone is insufficient. Approved accommodations apply.

Grading inquiries are due within seven calendar days of grade release in iCollege. Identify the rubric item and original submission evidence. Later inquiries and revised or missing work will not be considered.

#### Grading

Hidden tests follow the published contracts.

| Criterion | Points | Full-credit evidence |
| --- | --- | --- |
| Design and development | 10 | Design 3; smoke test 3; hand trace and progress records 4. |
| Controlled race and repair | 15 | Forced defined-behavior experiment 6; mutex repair 5; trace and reasoning 4. |
| Condition-variable queue | 30 | Protected FIFO and predicates 12; waits and notifications 10; lifecycle and STOP 8. |
| Semaphore queue | 20 | Permit initialization and order 9; protected queue and STOP 7; accounting equivalence 4. |
| Checker and tests | 15 | Independent checks 8; valid/invalid matrix 5; rejects corrupted traces 2. |
| Evidence and report | 10 | Two investigations 4; source-linked analysis 3; reproducibility, package, disclosure 3. |
| Total | 100 | No bonus points, extra-credit tasks, or optional graded components. |

Partial credit reflects demonstrated behavior and explanation. Do not hard-code public outputs. A single root cause should not receive repeated deductions across categories; independently missing evidence may be assessed separately.

### 11 Thread API guide and final checklist

Use this map to locate the relevant operations in the official documentation for your chosen language. It is an orientation guide, not a complete program.

| Purpose | C on Linux | C++20 | Java 17 or later |
| --- | --- | --- | --- |
| Start and join | `pthread_create`; `pthread_join` | `std::thread`; `join` | `Thread.start`; `Thread.join` |
| Mutex | `pthread_mutex_t`; `pthread_mutex_lock/unlock` | `std::mutex`; `lock_guard` or `unique_lock` | `ReentrantLock`; `lock/unlock` in `try/finally` |
| Condition wait | `pthread_cond_wait` with its mutex | `condition_variable.wait` with `unique_lock` | `Condition.await` with `ReentrantLock` |
| Notify waiters | `pthread_cond_signal/broadcast` | `notify_one/notify_all` | `Condition.signal/signalAll` |
| Semaphore | `sem_init`; `sem_wait`; `sem_post` | `counting_semaphore`; `acquire/release` | `Semaphore`; `acquire/release` |
| Atomic counter | `C11 atomic_int`; `atomic_load/store` | `std::atomic<int>`; `load/store` | `AtomicInteger`; `get/set` |

The words wait and signal describe concepts. In semaphore mode, use acquire/release or sem_wait/sem_post. In condition-variable mode, wait/await releases the associated mutex while waiting and reacquires it before returning. Keep these meanings distinct. For the race gates, choose a barrier or explicit synchronized handshake. Include the required POSIX and C11 headers for C, enable C++20 for C++, and handle Java checked interruption according to your documented policy. Check return values or exceptions rather than silently ignoring failed operations.

#### Final checklist

- All assessed code uses one permitted language, and README identifies the environment.

- Smoke test joins both workers before the final main message.

- Forced race ends at 1; repaired race ends at 2; actual output and explanations are saved.

- Both queue modes preserve FIFO and bounds, process each real job once, and terminate using one STOP per consumer.

- Every required valid trace passes the independent checker; both corrupted copies fail.

- All required tests and five stress runs per mode are saved separately, including summaries and checker exit statuses.

- Design, six-event hand trace, progress records, and both investigations are included.

- The ZIP contains source, checker, configurations, raw traces, evidence, README.txt, report.pdf, and AI_USE.txt.

- A clean extraction builds and runs using only README instructions. The iCollege submission is completed before its posted deadline.
