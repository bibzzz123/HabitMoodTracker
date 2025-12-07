Project Title: Personal Daily Habit & Mood Tracker
1. Brief Description
The Habit & Mood Tracker is a desktop application developed using the Java programming language and the Swing GUI toolkit. It functions as a comprehensive digital journal designed to help users build consistency in their daily routines while simultaneously monitoring their emotional well-being.

Unlike simple to-do lists, this system divides the day into Morning and Evening sessions, encouraging users to start and end their day with intention and reflection. It features a modern, "flat-design" user interface that includes interactive dashboards, dynamic data visualization (graphs and calendar heatmaps), and statistical tracking.

2. Core Purpose
The primary goal of this system is to promote self-improvement and mental awareness through data. It serves three specific purposes:

Routine Formation: By tracking specific habits (e.g., "Drink Water," "Study Java"), the system helps users visualize their consistency, creating a psychological incentive (streaks) to maintain good behaviors.

Emotional Pattern Recognition: By logging mood on a scale of 1-5 twice daily, users can use the "Insights" tab to identify trends. For example, a user might notice their mood drops on days they don't exercise.

Reflective Journaling: The system prompts the user with randomized reflection questions (e.g., "What are you grateful for?"), transforming the application from a simple tracker into a mindfulness tool.

3. Key Features
Dual-Session Tracking: Separate checklists and mood sliders for Morning and Evening check-ins.

Dynamic Habit Management: Users can add, delete, and customize their own list of habits.

Visual Analytics:

Mood Graph: A line chart that renders the user's emotional trend over time.

Heatmap Calendar: A monthly view that highlights active days and provides a summary of past entries upon clicking.

Gamification Stats: Displays "Current Streak," "Total Habits Done," and "Average Mood" to motivate the user.

Historical Navigation: Allows users to travel back to previous dates to view or edit past entries.

4. Technical Scope
Language: Java (JDK 8+)

UI Framework: Swing (JFrame, JPanel, Graphics2D)

Data Structure: HashMap for O(1) retrieval of daily records and ArrayList for dynamic habit lists.

Architecture: Object-Oriented Design (separating Logic, UI, and Data Models).