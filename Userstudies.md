The user study examples and tasks (with answers) are in [Userstudy_tasks.md](https://github.students.cs.ubc.ca/CPSC410-2025W-T2/Project1Group3/blob/0ffe4ddc5a2b89c3662f8d196b8cdaaee1198b6b/Userstudy_tasks.md) 
# User Study 1

### What did they find easy/difficult?
- Overall, users found the syntax easy to grasp, and the semantics conceptually understandable. Users reported that they were easily able to learn to utilize the DSL and complete our simple study tasks, thanks to the code examples and user documentation. As time went on, they became more comfortable with the syntax requirements, such as putting column names in quotations. Overall, for completely new users with no CS background, we thought they performed well on the tasks. 
- However, users also mentioned a couple points of confusion. One problem we identified is that users were confused about when to output a value, versus when to keep a value for use in another statement. Another user mentioned that they were unsure about which commands modified the dataset, versus which commands provided them some information. Users struggled more with our more difficult tasks, but mentioned they would have been more comfortable if they had more time to get accustomed to the syntax and documentation. 

### What did you learn from your user(s)?
- We learned of some syntax adjustments that could improve the understandability of the language for users from a non-CS background.
- We also got feedback about the understandability of our documentation and examples.
- Most importantly, we gained perspective on the usability of our DSL from students with little to no prior computer science knowledge, which is crucial because this is our target user demographic.

### Is there anything you would have done differently? Can this be done for your final user study?
Overall, we found our user study to be insightful. For our final study, we would hope to have more participants and include people from a wide range of backgrounds, so that we can accurately assess how the system performs for a variety of people who may require it for EDA. In the future, we also hope to evaluate how the system performs in realistic contexts, where a user is utilizing it for the entirety of their EDA.  

### What changes to your language design have you made so far, or are considering?
- Replaced `count of` with `count`
- Replaced `get` and `create` with `output`
- Added ability to output anything (to differentiate from stuff being used in other statements)

### How does this affect the example snippets you include here?
- 'count of rows where ‘Region’ is “Ontario”' changes to 'count rows where ‘Region’ is “Ontario"'
- 'create scatter plot of ‘Revenue’ vs ‘Cost’ by ‘Region’' changes to 'output scatter plot of ‘Revenue’ vs ‘Cost’ by ‘Region’'

# User Study 2

Users were able to quickly complete the easy task. The examples made things easier, because the user could see exactly what statements were valid. There was a question about how the output works.

The second task was more difficult, there were some things that weren't completely intuitive, and so even with the examples it took some time to look at the documentation and check if an operation was possible.

A little confused about the state of the dataset and how it changes with each command, how the outputs work with each command, when are they displayed. After they worked with the frontend a little bit that became clear to them.

Overall, users were able to complete the tasks more quickly and easily compared to in user study 1.
