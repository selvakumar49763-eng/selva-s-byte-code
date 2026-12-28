package com.example.data

import com.example.model.EbookChapter
import com.example.model.EbookItem

object EbookCatalog {
    val items: List<EbookItem> = listOf(
        EbookItem(
            key = "python_tamil_handbook",
            title = "Python Foundations Handbook",
            subtitle = "Variables, data types & functions explained cleanly",
            author = "Selva's Byte Code",
            level = "Beginner",
            pagesLabel = "6-Page PDF",
            coverKey = "python",
            fileName = "SelvasByteCode_Python_Foundations.pdf",
            summary = "A concise pocket guide covering Python variables, dynamic typing, control flow, clean functions, and bytecode compilation inside CPython.",
            chapters = listOf(
                EbookChapter(
                    number = 1,
                    title = "Variables & Dynamic Typing",
                    keyPoint = "Python binds names directly to objects in memory. Check types with type() and favor descriptive snake_case names.",
                    codeSnippet = "channel = \"Selva's Byte Code\"\nviews = 12500\nis_live = True\nprint(type(channel), type(views))",
                ),
                EbookChapter(
                    number = 2,
                    title = "Core Data Structures",
                    keyPoint = "Use lists for ordered mutable data, tuples for fixed records, sets for unique lookup, and dicts for O(1) key-value access.",
                    codeSnippet = "topics = [\"Variables\", \"Loops\", \"Functions\"]\nprofile = {\"handle\": \"@selvasbytecode\", \"lang\": \"Tamil\"}",
                ),
                EbookChapter(
                    number = 3,
                    title = "Reusable Functions & Scope",
                    keyPoint = "Keep each function focused on one job, use type hints for readability, and return values instead of mutating globals.",
                    codeSnippet = "def greet_coder(name: str) -> str:\n    return f\"Welcome, {name}! Let's code.\"\n\nprint(greet_coder(\"Devs\"))",
                ),
                EbookChapter(
                    number = 4,
                    title = "Peeking Into Python Bytecode",
                    keyPoint = "CPython compiles your .py source into bytecode instructions (.pyc) executed by the Python Virtual Machine (PVM).",
                    codeSnippet = "import dis\ndef add(a, b):\n    return a + b\ndis.dis(add)  # Inspect LOAD_FAST & BINARY_OP",
                ),
            ),
        ),
        EbookItem(
            key = "bytecode_internals_guide",
            title = "ByteCode Internals Pocket Guide",
            subtitle = "From source code to JVM & PVM execution",
            author = "Selva's Byte Code",
            level = "Intermediate",
            pagesLabel = "6-Page PDF",
            coverKey = "algo",
            fileName = "SelvasByteCode_ByteCode_Internals.pdf",
            summary = "Understand lexing, parsing, ASTs, stack-based bytecode instructions, and JIT optimizations across modern runtimes.",
            chapters = listOf(
                EbookChapter(
                    number = 1,
                    title = "Compiler Pipeline Overview",
                    keyPoint = "Source text flows through Lexer -> Tokens -> Parser -> AST -> Bytecode Compiler -> Virtual Machine loop.",
                    codeSnippet = "source -> tokens -> AST -> bytecode -> VM\n# Clean separation enables portability",
                ),
                EbookChapter(
                    number = 2,
                    title = "Stack vs Register Machines",
                    keyPoint = "JVM and CPython push/pop operands on an evaluation stack, while Dalvik/ART use register instructions for compact Android execution.",
                    codeSnippet = "LOAD_FAST   0 (x)\nLOAD_CONST  1 (10)\nBINARY_ADD\nRETURN_VALUE",
                ),
                EbookChapter(
                    number = 3,
                    title = "Hotspot & JIT Warmup",
                    keyPoint = "Frequently executed loops become hot paths that JIT compilers lower straight to native CPU instructions for speed.",
                    codeSnippet = "for i in range(100_000):\n    total += i  # Prime candidate for optimization",
                ),
                EbookChapter(
                    number = 4,
                    title = "Writing Bytecode-Friendly Code",
                    keyPoint = "Avoid repeated allocations inside tight loops, prefer local variables over global lookups, and measure with profilers first.",
                    codeSnippet = "def fast_sum(nums):\n    local_sum = 0\n    for n in nums:\n        local_sum += n\n    return local_sum",
                ),
            ),
        ),
        EbookItem(
            key = "dsa_interview_cheatsheet",
            title = "DSA Quick-Recall Playbook",
            subtitle = "Patterns, Big-O tables & clean problem templates",
            author = "Selva's Byte Code",
            level = "All Levels",
            pagesLabel = "6-Page PDF",
            coverKey = "algo",
            fileName = "SelvasByteCode_DSA_Playbook.pdf",
            summary = "Master sliding windows, two pointers, hash maps, BFS/DFS, and binary search with readable Python templates.",
            chapters = listOf(
                EbookChapter(
                    number = 1,
                    title = "Big-O Complexity Essentials",
                    keyPoint = "Optimize bottlenecks: O(1) hash lookup, O(log n) binary search, O(n) single pass, O(n log n) sorting.",
                    codeSnippet = "seen = {}\nfor i, n in enumerate(nums):\n    if target - n in seen:\n        return [seen[target - n], i]\n    seen[n] = i",
                ),
                EbookChapter(
                    number = 2,
                    title = "Two Pointers & Sliding Window",
                    keyPoint = "Shrink or expand a window cleanly to solve subarray and palindrome tasks in linear time and constant space.",
                    codeSnippet = "left = 0\nfor right, ch in enumerate(s):\n    while window_invalid():\n        left += 1",
                ),
                EbookChapter(
                    number = 3,
                    title = "Binary Search Template",
                    keyPoint = "Guard boundaries carefully using mid = lo + (hi - lo) // 2 and verify loop invariants on 1- and 2-element cases.",
                    codeSnippet = "lo, hi = 0, len(arr) - 1\nwhile lo <= hi:\n    mid = lo + (hi - lo) // 2\n    if arr[mid] == x: return mid\n    if arr[mid] < x: lo = mid + 1\n    else: hi = mid - 1",
                ),
                EbookChapter(
                    number = 4,
                    title = "Graph Traversal (BFS / DFS)",
                    keyPoint = "Use deque for shortest-path BFS and recursion/stack for DFS component exploration; always track visited nodes.",
                    codeSnippet = "from collections import deque\nq = deque([start])\nvisited = {start}\nwhile q:\n    node = q.popleft()",
                ),
            ),
        ),
        EbookItem(
            key = "creator_workflow_kit",
            title = "Coding Creator Launch Kit",
            subtitle = "YouTube script structure, tags & Instagram repurposing",
            author = "Selva's Byte Code",
            level = "Creator",
            pagesLabel = "6-Page PDF",
            coverKey = "python",
            fileName = "SelvasByteCode_Creator_Kit.pdf",
            summary = "A step-by-step workflow checklist for publishing programming tutorials, timing premieres, and turning clips into Instagram Reels.",
            chapters = listOf(
                EbookChapter(
                    number = 1,
                    title = "The 3-Act Tutorial Hook",
                    keyPoint = "Show the final working output in the first 12 seconds, state the problem clearly, then walk through code line-by-line.",
                    codeSnippet = "00:00 Final Result Demo\n00:15 Why Beginners Get Stuck\n00:45 Clean Step-by-Step Build",
                ),
                EbookChapter(
                    number = 2,
                    title = "Title & SEO Tag Checklist",
                    keyPoint = "Lead with the exact concept users search for, include language (Tamil/Python), and keep titles concise under 60 characters.",
                    codeSnippet = "Template: [Concept] Explained in 10 Mins | Python Tamil\nTags: python, coding tamil, selvasbytecode",
                ),
                EbookChapter(
                    number = 3,
                    title = "Instagram Reels Repurposing",
                    keyPoint = "Clip a single 'aha!' tip under 45 seconds, add bold subtitles, and point viewers to the full YouTube walkthrough.",
                    codeSnippet = "Hook -> Live Code Tip -> Quick Result\nCTA: Full tutorial on @selvasbytecode",
                ),
                EbookChapter(
                    number = 4,
                    title = "Consistent Weekly Cadence",
                    keyPoint = "Batch record on weekends, schedule auto-post reminders in Studio, and host one live Q&A session every month.",
                    codeSnippet = "Mon: Script | Tue: Record | Thu: Schedule\nSat: YouTube Drop + IG Reel + Live Q&A",
                ),
            ),
        ),
    )

    fun findByKey(key: String): EbookItem? = items.firstOrNull { it.key == key }
}
