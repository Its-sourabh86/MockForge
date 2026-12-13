-- Day 8: Seed 32 curated DSA, SQL, System Design, and Frontend problems
INSERT INTO problems (
    slug, title, round_type, difficulty, companies_json, topics_json,
    statement, examples_json, constraints_json, starter_code_json, sample_tests_json, hidden_tests_json
) VALUES
-- ==================== DSA (20) ====================
(
    'two-sum', 'Two Sum', 'dsa', 'Easy',
    '["Google","Amazon","Microsoft","Flipkart"]'::jsonb,
    '["Arrays","Hash Table"]'::jsonb,
    'Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target. You may assume each input has exactly one solution.',
    '[{"input":"nums = [2,7,11,15], target = 9","output":"[0,1]"},{"input":"nums = [3,2,4], target = 6","output":"[1,2]"}]'::jsonb,
    '["2 <= nums.length <= 10^4","-10^9 <= nums[i] <= 10^9"]'::jsonb,
    '{"java":"class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        return new int[]{};\n    }\n}","python":"def two_sum(nums, target):\n    pass","cpp":"vector<int> twoSum(vector<int>& nums, int target) {\n    return {};\n}","javascript":"function twoSum(nums, target) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"4\n2 7 11 15\n9","expected":"0 1"},{"stdin":"3\n3 2 4\n6","expected":"1 2"}]'::jsonb,
    '[{"stdin":"2\n3 3\n6","expected":"0 1"},{"stdin":"4\n-1 -2 -3 -4\n-6","expected":"1 3"}]'::jsonb
),
(
    'best-time-to-buy-sell-stock', 'Best Time to Buy and Sell Stock', 'dsa', 'Easy',
    '["Amazon","Microsoft","Goldman Sachs","Flipkart"]'::jsonb,
    '["Arrays","Greedy"]'::jsonb,
    'Given an array prices where prices[i] is the price of a given stock on the ith day, maximize your profit by choosing a single day to buy and a future day to sell.',
    '[{"input":"prices = [7,1,5,3,6,4]","output":"5"},{"input":"prices = [7,6,4,3,1]","output":"0"}]'::jsonb,
    '["1 <= prices.length <= 10^5","0 <= prices[i] <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int maxProfit(int[] prices) {\n        return 0;\n    }\n}","python":"def max_profit(prices):\n    pass","cpp":"int maxProfit(vector<int>& prices) {\n    return 0;\n}","javascript":"function maxProfit(prices) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"6\n7 1 5 3 6 4","expected":"5"},{"stdin":"5\n7 6 4 3 1","expected":"0"}]'::jsonb,
    '[{"stdin":"1\n5","expected":"0"},{"stdin":"4\n1 2 3 4","expected":"3"}]'::jsonb
),
(
    'valid-parentheses', 'Valid Parentheses', 'dsa', 'Easy',
    '["Google","Meta","Amazon","Razorpay"]'::jsonb,
    '["Stack","Strings"]'::jsonb,
    'Given a string s containing just the characters (, ), {, }, [ and ], determine if the input string is valid.',
    '[{"input":"s = \"()[]{}\"","output":"true"},{"input":"s = \"(]\"","output":"false"}]'::jsonb,
    '["1 <= s.length <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public boolean isValid(String s) {\n        return false;\n    }\n}","python":"def is_valid(s):\n    pass","cpp":"bool isValid(string s) {\n    return false;\n}","javascript":"function isValid(s) {\n  return false;\n}"}'::jsonb,
    '[{"stdin":"()[]{}","expected":"true"},{"stdin":"(]","expected":"false"}]'::jsonb,
    '[{"stdin":"([{}])","expected":"true"},{"stdin":"((","expected":"false"}]'::jsonb
),
(
    'maximum-subarray', 'Maximum Subarray (Kadane''s Algorithm)', 'dsa', 'Medium',
    '["Microsoft","Amazon","LinkedIn","Uber"]'::jsonb,
    '["Arrays","Dynamic Programming"]'::jsonb,
    'Given an integer array nums, find the contiguous subarray with the largest sum, and return its sum.',
    '[{"input":"nums = [-2,1,-3,4,-1,2,1,-5,4]","output":"6"}]'::jsonb,
    '["1 <= nums.length <= 10^5","-10^4 <= nums[i] <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int maxSubArray(int[] nums) {\n        return 0;\n    }\n}","python":"def max_sub_array(nums):\n    pass","cpp":"int maxSubArray(vector<int>& nums) {\n    return 0;\n}","javascript":"function maxSubArray(nums) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"9\n-2 1 -3 4 -1 2 1 -5 4","expected":"6"},{"stdin":"1\n1","expected":"1"}]'::jsonb,
    '[{"stdin":"3\n-3 -2 -1","expected":"-1"},{"stdin":"5\n5 4 -1 7 8","expected":"23"}]'::jsonb
),
(
    'merge-intervals', 'Merge Intervals', 'dsa', 'Medium',
    '["Google","Meta","Uber","Atlassian"]'::jsonb,
    '["Arrays","Intervals","Sorting"]'::jsonb,
    'Given an array of intervals where intervals[i] = [start_i, end_i], merge all overlapping intervals and return the non-overlapping intervals.',
    '[{"input":"intervals = [[1,3],[2,6],[8,10],[15,18]]","output":"[[1,6],[8,10],[15,18]]"}]'::jsonb,
    '["1 <= intervals.length <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int[][] merge(int[][] intervals) {\n        return new int[][]{};\n    }\n}","python":"def merge(intervals):\n    pass","cpp":"vector<vector<int>> merge(vector<vector<int>>& intervals) {\n    return {};\n}","javascript":"function merge(intervals) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"4\n1 3\n2 6\n8 10\n15 18","expected":"1 6\n8 10\n15 18"}]'::jsonb,
    '[{"stdin":"2\n1 4\n4 5","expected":"1 5"}]'::jsonb
),
(
    'longest-substring-without-repeating', 'Longest Substring Without Repeating Characters', 'dsa', 'Medium',
    '["Amazon","Google","Microsoft","Adobe"]'::jsonb,
    '["Strings","Sliding Window","Hash Table"]'::jsonb,
    'Given a string s, find the length of the longest substring without repeating characters.',
    '[{"input":"s = \"abcabcbb\"","output":"3"},{"input":"s = \"bbbbb\"","output":"1"}]'::jsonb,
    '["0 <= s.length <= 5 * 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int lengthOfLongestSubstring(String s) {\n        return 0;\n    }\n}","python":"def length_of_longest_substring(s):\n    pass","cpp":"int lengthOfLongestSubstring(string s) {\n    return 0;\n}","javascript":"function lengthOfLongestSubstring(s) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"abcabcbb","expected":"3"},{"stdin":"bbbbb","expected":"1"}]'::jsonb,
    '[{"stdin":"pwwkew","expected":"3"},{"stdin":"dvdf","expected":"3"}]'::jsonb
),
(
    'container-with-most-water', 'Container With Most Water', 'dsa', 'Medium',
    '["Amazon","Google","Flipkart","Swiggy"]'::jsonb,
    '["Arrays","Two Pointers","Greedy"]'::jsonb,
    'Given n non-negative integers height[i], find two lines that together with the x-axis form a container that holds the most water.',
    '[{"input":"height = [1,8,6,2,5,4,8,3,7]","output":"49"}]'::jsonb,
    '["2 <= height.length <= 10^5"]'::jsonb,
    '{"java":"class Solution {\n    public int maxArea(int[] height) {\n        return 0;\n    }\n}","python":"def max_area(height):\n    pass","cpp":"int maxArea(vector<int>& height) {\n    return 0;\n}","javascript":"function maxArea(height) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"9\n1 8 6 2 5 4 8 3 7","expected":"49"}]'::jsonb,
    '[{"stdin":"2\n1 1","expected":"1"}]'::jsonb
),
(
    'search-in-rotated-sorted-array', 'Search in Rotated Sorted Array', 'dsa', 'Medium',
    '["Microsoft","Meta","Amazon","LinkedIn"]'::jsonb,
    '["Arrays","Binary Search"]'::jsonb,
    'Given a rotated sorted array nums of distinct integers and a target, return the index of target if it is in nums, or -1 if it is not. Must run in O(log n) time.',
    '[{"input":"nums = [4,5,6,7,0,1,2], target = 0","output":"4"}]'::jsonb,
    '["1 <= nums.length <= 5000"]'::jsonb,
    '{"java":"class Solution {\n    public int search(int[] nums, int target) {\n        return -1;\n    }\n}","python":"def search(nums, target):\n    pass","cpp":"int search(vector<int>& nums, int target) {\n    return -1;\n}","javascript":"function search(nums, target) {\n  return -1;\n}"}'::jsonb,
    '[{"stdin":"7\n4 5 6 7 0 1 2\n0","expected":"4"}]'::jsonb,
    '[{"stdin":"7\n4 5 6 7 0 1 2\n3","expected":"-1"}]'::jsonb
),
(
    'group-anagrams', 'Group Anagrams', 'dsa', 'Medium',
    '["Amazon","Uber","Atlassian","Zomato"]'::jsonb,
    '["Strings","Hash Table","Sorting"]'::jsonb,
    'Given an array of strings strs, group the anagrams together in any order.',
    '[{"input":"strs = [\"eat\",\"tea\",\"tan\",\"ate\",\"nat\",\"bat\"]","output":"[[\"bat\"],[\"nat\",\"tan\"],[\"ate\",\"eat\",\"tea\"]]"}]'::jsonb,
    '["1 <= strs.length <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public List<List<String>> groupAnagrams(String[] strs) {\n        return new ArrayList<>();\n    }\n}","python":"def group_anagrams(strs):\n    pass","cpp":"vector<vector<string>> groupAnagrams(vector<string>& strs) {\n    return {};\n}","javascript":"function groupAnagrams(strs) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"6\neat tea tan ate nat bat","expected":"3"}]'::jsonb,
    '[{"stdin":"1\na","expected":"1"}]'::jsonb
),
(
    'product-of-array-except-self', 'Product of Array Except Self', 'dsa', 'Medium',
    '["Meta","Amazon","Microsoft","Apple"]'::jsonb,
    '["Arrays","Prefix Sum"]'::jsonb,
    'Return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i], without using division, in O(n) time.',
    '[{"input":"nums = [1,2,3,4]","output":"[24,12,8,6]"}]'::jsonb,
    '["2 <= nums.length <= 10^5"]'::jsonb,
    '{"java":"class Solution {\n    public int[] productExceptSelf(int[] nums) {\n        return new int[]{};\n    }\n}","python":"def product_except_self(nums):\n    pass","cpp":"vector<int> productExceptSelf(vector<int>& nums) {\n    return {};\n}","javascript":"function productExceptSelf(nums) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"4\n1 2 3 4","expected":"24 12 8 6"}]'::jsonb,
    '[{"stdin":"5\n-1 1 0 -3 3","expected":"0 0 9 0 0"}]'::jsonb
),
(
    'koko-eating-bananas', 'Koko Eating Bananas', 'dsa', 'Medium',
    '["Google","Airbnb","Flipkart","PhonePe"]'::jsonb,
    '["Binary Search","Arrays"]'::jsonb,
    'Return the minimum integer eating speed k such that Koko can eat all piles of bananas within h hours.',
    '[{"input":"piles = [3,6,7,11], h = 8","output":"4"}]'::jsonb,
    '["1 <= piles.length <= 10^4","piles.length <= h <= 10^9"]'::jsonb,
    '{"java":"class Solution {\n    public int minEatingSpeed(int[] piles, int h) {\n        return 0;\n    }\n}","python":"def min_eating_speed(piles, h):\n    pass","cpp":"int minEatingSpeed(vector<int>& piles, int h) {\n    return 0;\n}","javascript":"function minEatingSpeed(piles, h) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"4\n3 6 7 11\n8","expected":"4"}]'::jsonb,
    '[{"stdin":"5\n30 11 23 4 20\n5","expected":"30"}]'::jsonb
),
(
    'lru-cache', 'LRU Cache', 'dsa', 'Medium',
    '["Google","Amazon","Microsoft","Uber","Razorpay"]'::jsonb,
    '["Design","Hash Table","Linked List"]'::jsonb,
    'Design a data structure that follows the constraints of a Least Recently Used (LRU) cache with O(1) average get and put operations.',
    '[{"input":"LRUCache(2), put(1,1), put(2,2), get(1), put(3,3), get(2)","output":"1, -1"}]'::jsonb,
    '["1 <= capacity <= 3000"]'::jsonb,
    '{"java":"class LRUCache {\n    public LRUCache(int capacity) {}\n    public int get(int key) { return -1; }\n    public void put(int key, int value) {}\n}","python":"class LRUCache:\n    def __init__(self, capacity: int):\n        pass","cpp":"class LRUCache {\npublic:\n    LRUCache(int capacity) {}\n};","javascript":"class LRUCache {\n  constructor(capacity) {}\n}"}'::jsonb,
    '[{"stdin":"2\nput 1 1\nput 2 2\nget 1\nput 3 3\nget 2","expected":"1\n-1"}]'::jsonb,
    '[{"stdin":"1\nput 2 1\nget 2\nput 3 2\nget 2","expected":"1\n-1"}]'::jsonb
),
(
    'binary-tree-level-order-traversal', 'Binary Tree Level Order Traversal', 'dsa', 'Medium',
    '["Amazon","Microsoft","Meta","Flipkart"]'::jsonb,
    '["Trees","BFS","Queue"]'::jsonb,
    'Given the root of a binary tree, return the level order traversal of its nodes'' values (from left to right, level by level).',
    '[{"input":"root = [3,9,20,null,null,15,7]","output":"[[3],[9,20],[15,7]]"}]'::jsonb,
    '["0 <= number of nodes <= 2000"]'::jsonb,
    '{"java":"class Solution {\n    public List<List<Integer>> levelOrder(TreeNode root) {\n        return new ArrayList<>();\n    }\n}","python":"def level_order(root):\n    pass","cpp":"vector<vector<int>> levelOrder(TreeNode* root) {\n    return {};\n}","javascript":"function levelOrder(root) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"7\n3 9 20 -1 -1 15 7","expected":"3\n9 20\n15 7"}]'::jsonb,
    '[{"stdin":"1\n1","expected":"1"}]'::jsonb
),
(
    'number-of-islands', 'Number of Islands', 'dsa', 'Medium',
    '["Amazon","Google","Microsoft","Uber"]'::jsonb,
    '["Graphs","DFS","BFS","Matrix"]'::jsonb,
    'Given an m x n 2D binary grid representing a map of 1s (land) and 0s (water), return the number of islands.',
    '[{"input":"grid = [[1,1,0],[1,1,0],[0,0,1]]","output":"2"}]'::jsonb,
    '["1 <= m, n <= 300"]'::jsonb,
    '{"java":"class Solution {\n    public int numIslands(char[][] grid) {\n        return 0;\n    }\n}","python":"def num_islands(grid):\n    pass","cpp":"int numIslands(vector<vector<char>>& grid) {\n    return 0;\n}","javascript":"function numIslands(grid) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"3 3\n110\n110\n001","expected":"2"}]'::jsonb,
    '[{"stdin":"2 2\n11\n11","expected":"1"}]'::jsonb
),
(
    'course-schedule', 'Course Schedule (Cycle Detection)', 'dsa', 'Medium',
    '["Google","Meta","Amazon","Atlassian"]'::jsonb,
    '["Graphs","Topological Sort","DFS"]'::jsonb,
    'There are numCourses courses labeled 0 to numCourses-1. Given prerequisites[i] = [a, b], return true if you can finish all courses.',
    '[{"input":"numCourses = 2, prerequisites = [[1,0]]","output":"true"},{"input":"numCourses = 2, prerequisites = [[1,0],[0,1]]","output":"false"}]'::jsonb,
    '["1 <= numCourses <= 2000"]'::jsonb,
    '{"java":"class Solution {\n    public boolean canFinish(int numCourses, int[][] prerequisites) {\n        return false;\n    }\n}","python":"def can_finish(num_courses, prerequisites):\n    pass","cpp":"bool canFinish(int numCourses, vector<vector<int>>& prerequisites) {\n    return false;\n}","javascript":"function canFinish(numCourses, prerequisites) {\n  return false;\n}"}'::jsonb,
    '[{"stdin":"2 1\n1 0","expected":"true"},{"stdin":"2 2\n1 0\n0 1","expected":"false"}]'::jsonb,
    '[{"stdin":"3 2\n1 0\n2 1","expected":"true"}]'::jsonb
),
(
    'coin-change', 'Coin Change', 'dsa', 'Medium',
    '["Amazon","Google","Flipkart","Adobe"]'::jsonb,
    '["Dynamic Programming","BFS"]'::jsonb,
    'Given an integer array coins representing coins of different denominations and an integer amount, return the fewest number of coins needed to make up that amount, or -1 if impossible.',
    '[{"input":"coins = [1,2,5], amount = 11","output":"3"}]'::jsonb,
    '["1 <= coins.length <= 12","0 <= amount <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int coinChange(int[] coins, int amount) {\n        return -1;\n    }\n}","python":"def coin_change(coins, amount):\n    pass","cpp":"int coinChange(vector<int>& coins, int amount) {\n    return -1;\n}","javascript":"function coinChange(coins, amount) {\n  return -1;\n}"}'::jsonb,
    '[{"stdin":"3\n1 2 5\n11","expected":"3"},{"stdin":"1\n2\n3","expected":"-1"}]'::jsonb,
    '[{"stdin":"1\n1\n0","expected":"0"}]'::jsonb
),
(
    'top-k-frequent-elements', 'Top K Frequent Elements', 'dsa', 'Medium',
    '["Meta","Amazon","Uber","Swiggy"]'::jsonb,
    '["Heap","Hash Table","Bucket Sort"]'::jsonb,
    'Given an integer array nums and an integer k, return the k most frequent elements in O(n log k) or better time.',
    '[{"input":"nums = [1,1,1,2,2,3], k = 2","output":"[1,2]"}]'::jsonb,
    '["1 <= nums.length <= 10^5"]'::jsonb,
    '{"java":"class Solution {\n    public int[] topKFrequent(int[] nums, int k) {\n        return new int[]{};\n    }\n}","python":"def top_k_frequent(nums, k):\n    pass","cpp":"vector<int> topKFrequent(vector<int>& nums, int k) {\n    return {};\n}","javascript":"function topKFrequent(nums, k) {\n  return [];\n}"}'::jsonb,
    '[{"stdin":"6\n1 1 1 2 2 3\n2","expected":"1 2"}]'::jsonb,
    '[{"stdin":"1\n1\n1","expected":"1"}]'::jsonb
),
(
    'trapping-rain-water', 'Trapping Rain Water', 'dsa', 'Hard',
    '["Google","Amazon","Goldman Sachs","Microsoft"]'::jsonb,
    '["Arrays","Two Pointers","Stack"]'::jsonb,
    'Given n non-negative integers representing an elevation map where the width of each bar is 1, compute how much water it can trap after raining.',
    '[{"input":"height = [0,1,0,2,1,0,1,3,2,1,2,1]","output":"6"}]'::jsonb,
    '["1 <= height.length <= 2 * 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public int trap(int[] height) {\n        return 0;\n    }\n}","python":"def trap(height):\n    pass","cpp":"int trap(vector<int>& height) {\n    return 0;\n}","javascript":"function trap(height) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"12\n0 1 0 2 1 0 1 3 2 1 2 1","expected":"6"}]'::jsonb,
    '[{"stdin":"6\n4 2 0 3 2 5","expected":"9"}]'::jsonb
),
(
    'merge-k-sorted-lists', 'Merge K Sorted Lists', 'dsa', 'Hard',
    '["Google","Meta","Amazon","Uber"]'::jsonb,
    '["Linked List","Heap","Divide and Conquer"]'::jsonb,
    'You are given an array of k linked-lists, each sorted in ascending order. Merge all the linked-lists into one sorted linked-list.',
    '[{"input":"lists = [[1,4,5],[1,3,4],[2,6]]","output":"[1,1,2,3,4,4,5,6]"}]'::jsonb,
    '["0 <= k <= 10^4"]'::jsonb,
    '{"java":"class Solution {\n    public ListNode mergeKLists(ListNode[] lists) {\n        return null;\n    }\n}","python":"def merge_k_lists(lists):\n    pass","cpp":"ListNode* mergeKLists(vector<ListNode*>& lists) {\n    return nullptr;\n}","javascript":"function mergeKLists(lists) {\n  return null;\n}"}'::jsonb,
    '[{"stdin":"3\n1 4 5\n1 3 4\n2 6","expected":"1 1 2 3 4 4 5 6"}]'::jsonb,
    '[{"stdin":"0","expected":""}]'::jsonb
),
(
    'word-ladder', 'Word Ladder', 'dsa', 'Hard',
    '["Amazon","Google","LinkedIn","Snap"]'::jsonb,
    '["Graphs","BFS","Strings"]'::jsonb,
    'Given two words, beginWord and endWord, and a dictionary wordList, return the number of words in the shortest transformation sequence from beginWord to endWord.',
    '[{"input":"beginWord = \"hit\", endWord = \"cog\", wordList = [\"hot\",\"dot\",\"dog\",\"lot\",\"log\",\"cog\"]","output":"5"}]'::jsonb,
    '["1 <= beginWord.length <= 10"]'::jsonb,
    '{"java":"class Solution {\n    public int ladderLength(String beginWord, String endWord, List<String> wordList) {\n        return 0;\n    }\n}","python":"def ladder_length(begin_word, end_word, word_list):\n    pass","cpp":"int ladderLength(string beginWord, string endWord, vector<string>& wordList) {\n    return 0;\n}","javascript":"function ladderLength(beginWord, endWord, wordList) {\n  return 0;\n}"}'::jsonb,
    '[{"stdin":"hit cog\n6\nhot dot dog lot log cog","expected":"5"}]'::jsonb,
    '[{"stdin":"hit cog\n5\nhot dot dog lot log","expected":"0"}]'::jsonb
),

-- ==================== SQL (4) ====================
(
    'second-highest-salary', 'Second Highest Salary', 'sql', 'Medium',
    '["Amazon","Microsoft","Flipkart","Paytm"]'::jsonb,
    '["SQL","Aggregation","Subqueries"]'::jsonb,
    'Write a SQL query to report the second highest distinct salary from the Employee(id, salary) table. If there is no second highest salary, return NULL.',
    '[{"input":"Employee: [(1,100),(2,200),(3,300)]","output":"200"}]'::jsonb,
    '["Table: Employee(id INT, salary INT)"]'::jsonb,
    '{"sql":"SELECT MAX(salary) AS SecondHighestSalary\nFROM Employee\nWHERE salary < (SELECT MAX(salary) FROM Employee);"}'::jsonb,
    '[{"stdin":"Employee(1,100),(2,200),(3,300)","expected":"200"}]'::jsonb,
    '[{"stdin":"Employee(1,100)","expected":"NULL"}]'::jsonb
),
(
    'department-top-three-salaries', 'Department Top Three Salaries', 'sql', 'Hard',
    '["Google","Amazon","Uber","Zomato"]'::jsonb,
    '["SQL","Window Functions","Joins"]'::jsonb,
    'Find the employees who earn one of the top three unique salaries in each department using Employee and Department tables.',
    '[{"input":"Employee + Department","output":"Top 3 earners per department"}]'::jsonb,
    '["Tables: Employee(id, name, salary, departmentId), Department(id, name)"]'::jsonb,
    '{"sql":"-- Write your PostgreSQL / SQLite query here\nSELECT d.name AS Department, e.name AS Employee, e.salary AS Salary\nFROM Employee e JOIN Department d ON e.departmentId = d.id;"}'::jsonb,
    '[{"stdin":"Sample 2 departments","expected":"Max, Joe, Randy, Will"}]'::jsonb,
    '[{"stdin":"Tied salaries","expected":"All tied top 3 included"}]'::jsonb
),
(
    'customers-who-never-order', 'Customers Who Never Order', 'sql', 'Easy',
    '["Amazon","Flipkart","Swiggy"]'::jsonb,
    '["SQL","Left Join"]'::jsonb,
    'Find all customers from Customers(id, name) who never placed an order in Orders(id, customerId).',
    '[{"input":"Customers: Joe, Henry, Sam, Max","output":"Henry, Max"}]'::jsonb,
    '["Tables: Customers(id, name), Orders(id, customerId)"]'::jsonb,
    '{"sql":"SELECT c.name AS Customers\nFROM Customers c\nLEFT JOIN Orders o ON c.id = o.customerId\nWHERE o.id IS NULL;"}'::jsonb,
    '[{"stdin":"4 customers, 2 orders","expected":"Henry\nMax"}]'::jsonb,
    '[{"stdin":"0 orders","expected":"All customers"}]'::jsonb
),
(
    'monthly-revenue-retention', 'Monthly Active Users & Revenue Retention', 'sql', 'Medium',
    '["Razorpay","PhonePe","CRED","Uber"]'::jsonb,
    '["SQL","Window Functions","Group By"]'::jsonb,
    'Given Transactions(id, user_id, amount, created_at), compute monthly total revenue and month-over-month growth percentage.',
    '[{"input":"Transactions table","output":"month, revenue, mom_growth_pct"}]'::jsonb,
    '["Table: Transactions(id, user_id, amount, created_at)"]'::jsonb,
    '{"sql":"-- Use DATE_TRUNC and LAG() window function\nSELECT DATE_TRUNC(''month'', created_at) AS month, SUM(amount) AS revenue\nFROM Transactions\nGROUP BY 1 ORDER BY 1;"}'::jsonb,
    '[{"stdin":"3 months transactions","expected":"MoM %"}]'::jsonb,
    '[{"stdin":"Single month","expected":"NULL growth"}]'::jsonb
),

-- ==================== SYSTEM DESIGN (5) ====================
(
    'design-url-shortener', 'Design a URL Shortener (TinyURL)', 'system_design', 'Easy',
    '["Google","Amazon","Flipkart","Atlassian"]'::jsonb,
    '["System Design","Hashing","Caching","Databases"]'::jsonb,
    'Design a scalable URL shortening service like bit.ly / TinyURL supporting 100M DAU, custom aliases, analytics, and <10ms redirect latency.',
    '[{"input":"POST /shorten -> short.ly/abc123","output":"301/302 Redirect + Click Analytics"}]'::jsonb,
    '["Read:Write ratio 100:1","99.99% availability"]'::jsonb,
    '{}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'design-rate-limiter', 'Design a Distributed Rate Limiter', 'system_design', 'Medium',
    '["Razorpay","Stripe","Uber","Cloudflare"]'::jsonb,
    '["System Design","Redis","Concurrency","API Gateway"]'::jsonb,
    'Design a distributed API rate limiter supporting Token Bucket / Sliding Window algorithms across multiple API gateway nodes with Redis.',
    '[{"input":"100 req/min per user_id","output":"200 OK or 429 Too Many Requests"}]'::jsonb,
    '["<2ms overhead per request","Handle race conditions atomically"]'::jsonb,
    '{}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'design-notification-service', 'Design a Scalable Notification Service', 'system_design', 'Medium',
    '["Swiggy","Zomato","PhonePe","Amazon"]'::jsonb,
    '["System Design","Message Queues","Kafka","Reliability"]'::jsonb,
    'Design a multi-channel notification platform (Push, SMS, Email) handling flash-sale traffic spikes, retries, dead-letter queues, and user preferences.',
    '[{"input":"10M push notifications in 5 mins","output":"At-least-once delivery + rate control"}]'::jsonb,
    '["Prioritize OTPs over promotional alerts"]'::jsonb,
    '{}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'design-whatsapp-chat', 'Design Real-Time Chat System (WhatsApp)', 'system_design', 'Hard',
    '["Meta","Google","Microsoft","Slack"]'::jsonb,
    '["System Design","WebSockets","NoSQL","Sharding"]'::jsonb,
    'Design a 1:1 and group messaging system with online presence, read receipts, media sharing, and offline message delivery.',
    '[{"input":"50M concurrent WebSocket connections","output":"<100ms message delivery"}]'::jsonb,
    '["Support group chats up to 500 members"]'::jsonb,
    '{}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'design-uber-dispatch', 'Design Ride-Sharing Dispatch (Uber)', 'system_design', 'Hard',
    '["Uber","Ola","Google","DoorDash"]'::jsonb,
    '["System Design","Geohashing","QuadTree","Streaming"]'::jsonb,
    'Design the real-time location tracking and driver-rider matching engine for a ride-sharing platform handling millions of location updates per second.',
    '[{"input":"Driver GPS ping every 4s","output":"Nearest available driver match"}]'::jsonb,
    '["High write throughput for driver locations"]'::jsonb,
    '{}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),

-- ==================== FRONTEND (3) ====================
(
    'debounced-autocomplete-search', 'Build Debounced Autocomplete Search', 'frontend', 'Medium',
    '["Google","Flipkart","Atlassian","Swiggy"]'::jsonb,
    '["React","TypeScript","Performance","Debouncing"]'::jsonb,
    'Build a debounced search input in React + TypeScript that cancels stale in-flight requests using AbortController and supports keyboard navigation.',
    '[{"input":"Rapid typing: r -> re -> rea -> react","output":"Single API call for react"}]'::jsonb,
    '["300ms debounce","Prevent race conditions"]'::jsonb,
    '{"javascript":"export function SearchBox() {\n  return null;\n}"}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'infinite-scroll-feed', 'Virtual / Infinite Scroll Feed', 'frontend', 'Medium',
    '["Meta","LinkedIn","Zomato","CRED"]'::jsonb,
    '["React","IntersectionObserver","Performance"]'::jsonb,
    'Implement an infinite-scrolling list using IntersectionObserver with loading skeletons, error retry, and scroll-position preservation.',
    '[{"input":"Scroll to bottom sentinel","output":"Fetch next page seamlessly"}]'::jsonb,
    '["Avoid duplicate page fetches"]'::jsonb,
    '{"javascript":"export function InfiniteFeed() {\n  return null;\n}"}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
),
(
    'accessible-modal-tabs', 'Accessible Modal & Keyboard Tabs', 'frontend', 'Easy',
    '["Atlassian","Microsoft","Razorpay","Adobe"]'::jsonb,
    '["React","Accessibility","DOM","CSS"]'::jsonb,
    'Build a reusable Modal dialog with focus trap, Escape-to-close, backdrop click, and ARIA attributes.',
    '[{"input":"Press Escape or Tab inside modal","output":"Closes or cycles focus inside modal"}]'::jsonb,
    '["WCAG AA keyboard accessible"]'::jsonb,
    '{"javascript":"export function AccessibleModal() {\n  return null;\n}"}'::jsonb,
    '[]'::jsonb,
    '[]'::jsonb
)
ON CONFLICT (slug) DO NOTHING;
