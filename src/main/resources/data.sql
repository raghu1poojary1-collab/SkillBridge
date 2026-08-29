-- Insert Default Demo User (username: demo, password: password123 hashed via SHA-256)
INSERT INTO users (username, password) VALUES ('demo', 'ef92b778bafe771e8929ab57e5af7f8eefd01093c865024c23a1a36cbfd3f00d');

-- Insert Roles
INSERT INTO roles (name) VALUES 
('Frontend Developer'), ('Full Stack Developer'), ('Java Developer'), 
('Python Developer'), ('Data Analyst'), ('Data Scientist'), 
('AI/ML Engineer'), ('DevOps Engineer');

-- Insert Skills
INSERT INTO skills (name) VALUES 
('HTML'), ('CSS'), ('JavaScript'), ('React'), ('Git'), ('TypeScript'), 
('Responsive Design'), ('REST APIs'), ('Node.js'), ('SQL'), ('Authentication'), 
('Database'), ('Java'), ('OOP'), ('Collections'), ('Exception Handling'), 
('Spring Boot'), ('Python'), ('Data Structures'), ('Django/Flask'), 
('Excel'), ('Statistics'), ('Data Visualization'), ('Data Cleaning'), 
('Machine Learning'), ('Pandas/NumPy'), ('Deep Learning'), ('Model Deployment'), 
('Linux'), ('CI/CD'), ('Docker'), ('Kubernetes'), ('Cloud (AWS/Azure/GCP)'), ('Scripting');

-- Insert Role Requirements
INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'HTML' as name, 5 as weight UNION SELECT 'CSS', 4 UNION SELECT 'JavaScript', 5 
    UNION SELECT 'React', 5 UNION SELECT 'Git', 3 UNION SELECT 'TypeScript', 4 
    UNION SELECT 'Responsive Design', 4 UNION SELECT 'REST APIs', 3
) w ON s.name = w.name WHERE r.name = 'Frontend Developer';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'HTML' as name, 4 as weight UNION SELECT 'CSS', 3 UNION SELECT 'JavaScript', 5 
    UNION SELECT 'React', 4 UNION SELECT 'Node.js', 5 UNION SELECT 'SQL', 4 
    UNION SELECT 'Git', 3 UNION SELECT 'REST APIs', 5 UNION SELECT 'Authentication', 4 
    UNION SELECT 'Database', 4
) w ON s.name = w.name WHERE r.name = 'Full Stack Developer';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'Java' as name, 5 as weight UNION SELECT 'OOP', 5 UNION SELECT 'Collections', 4 
    UNION SELECT 'Exception Handling', 4 UNION SELECT 'SQL', 4 UNION SELECT 'Git', 3 
    UNION SELECT 'Spring Boot', 5 UNION SELECT 'REST APIs', 4 UNION SELECT 'Database', 4
) w ON s.name = w.name WHERE r.name = 'Java Developer';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'Python' as name, 5 as weight UNION SELECT 'OOP', 4 UNION SELECT 'Data Structures', 4 
    UNION SELECT 'SQL', 4 UNION SELECT 'Git', 3 UNION SELECT 'REST APIs', 4 
    UNION SELECT 'Django/Flask', 5 UNION SELECT 'Database', 4
) w ON s.name = w.name WHERE r.name = 'Python Developer';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'SQL' as name, 5 as weight UNION SELECT 'Excel', 4 UNION SELECT 'Python', 4 
    UNION SELECT 'Statistics', 4 UNION SELECT 'Data Visualization', 5 UNION SELECT 'Data Cleaning', 5
) w ON s.name = w.name WHERE r.name = 'Data Analyst';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'Python' as name, 5 as weight UNION SELECT 'Statistics', 5 UNION SELECT 'Machine Learning', 5 
    UNION SELECT 'SQL', 4 UNION SELECT 'Data Visualization', 4 UNION SELECT 'Pandas/NumPy', 5
) w ON s.name = w.name WHERE r.name = 'Data Scientist';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'Python' as name, 5 as weight UNION SELECT 'Machine Learning', 5 UNION SELECT 'Deep Learning', 5 
    UNION SELECT 'Statistics', 4 UNION SELECT 'Data Structures', 4 UNION SELECT 'Model Deployment', 5
) w ON s.name = w.name WHERE r.name = 'AI/ML Engineer';

INSERT INTO role_requirements (role_id, skill_id, importance_weight)
SELECT r.id, s.id, w.weight FROM roles r JOIN skills s JOIN (
    SELECT 'Linux' as name, 5 as weight UNION SELECT 'Git', 4 UNION SELECT 'CI/CD', 5 
    UNION SELECT 'Docker', 5 UNION SELECT 'Kubernetes', 4 UNION SELECT 'Cloud (AWS/Azure/GCP)', 5 
    UNION SELECT 'Scripting', 4
) w ON s.name = w.name WHERE r.name = 'DevOps Engineer';

-- Insert Skill Details
INSERT INTO skill_details (skill_id, why_it_matters, what_to_learn, practice_project)
SELECT id, 'The backbone of the web; crucial for creating structured web pages.', '1. Semantic HTML\n2. Forms & Inputs\n3. Accessibility (a11y) basics', 'Build a personal portfolio layout with semantic tags.' FROM skills WHERE name = 'HTML'
UNION ALL SELECT id, 'Makes the web look good; essential for layout and responsive design.', '1. Flexbox & Grid\n2. Media queries\n3. Selectors & Specificity', 'Clone the homepage of a popular website (like Netflix or Google).' FROM skills WHERE name = 'CSS'
UNION ALL SELECT id, 'Powers interactive web elements and modern frontend frameworks.', '1. DOM Manipulation\n2. ES6+ syntax (arrow functions, destructuring)\n3. Promises & Async/Await', 'Create a dynamic To-Do list app with local storage.' FROM skills WHERE name = 'JavaScript'
UNION ALL SELECT id, 'The standard language for data manipulation, scripting, and ML backend systems.', '1. Basic syntax & loops\n2. Functions & OOP\n3. Error handling & file I/O', 'Build a CLI web scraper using BeautifulSoup or requests.' FROM skills WHERE name = 'Python'
UNION ALL SELECT id, 'The universal language for querying, manipulating, and analyzing relational databases.', '1. Joins (Inner, Left, Right)\n2. Group By & Aggregation\n3. Subqueries & CTEs', 'Design a database for a library and write complex queries to find top borrowers.' FROM skills WHERE name = 'SQL'
UNION ALL SELECT id, 'Essential for version control and collaborating on code with other developers.', '1. Commit & Branching basics\n2. Merging & resolving conflicts\n3. Pull Requests (PRs)', 'Collaborate with a friend to build a simple app using a shared GitHub repo.' FROM skills WHERE name = 'Git'
UNION ALL SELECT id, 'The industry standard for building scalable and maintainable frontend UIs.', '1. Components & Props\n2. Hooks (useState, useEffect)\n3. State Management', 'Build a movie search app fetching data from the OMDB API.' FROM skills WHERE name = 'React'
UNION ALL SELECT id, 'Allows applications to communicate with external services over the web.', '1. HTTP Methods (GET, POST, PUT, DELETE)\n2. Status codes\n3. JSON formatting', 'Build a weather dashboard fetching data from a public REST API.' FROM skills WHERE name = 'REST APIs'
UNION ALL SELECT id, 'Fundamental paradigm for structuring complex applications in languages like Java, C++, Python.', '1. Classes & Objects\n2. Inheritance & Polymorphism\n3. Encapsulation & Abstraction', 'Build a console-based banking system with different account types.' FROM skills WHERE name = 'OOP'
UNION ALL SELECT id, 'Optimizes how data is stored and retrieved, critical for algorithmic efficiency and interviews.', '1. Arrays & Linked Lists\n2. Hash Maps\n3. Trees & Graphs', 'Implement your own Hash Map from scratch with collision handling.' FROM skills WHERE name = 'Data Structures'
UNION ALL SELECT id, 'The foundation for data analysis and machine learning.', '1. Descriptive Statistics\n2. Probability distributions\n3. Hypothesis testing (A/B testing)', 'Analyze a Kaggle dataset to find significant correlations between variables.' FROM skills WHERE name = 'Statistics'
UNION ALL SELECT id, 'Empowers predictive modeling and AI capabilities.', '1. Supervised vs Unsupervised learning\n2. Linear/Logistic Regression\n3. Decision Trees & Random Forests', 'Train a model to predict housing prices using Scikit-Learn.' FROM skills WHERE name = 'Machine Learning'
UNION ALL SELECT id, 'Helps stakeholders understand data through graphs and dashboards.', '1. Chart types (bar, line, scatter)\n2. Matplotlib/Seaborn\n3. Dashboarding tools (Tableau/PowerBI)', 'Create an interactive dashboard of COVID-19 trends.' FROM skills WHERE name = 'Data Visualization'
UNION ALL SELECT id, 'The enterprise standard for robust, large-scale backend applications.', '1. Static typing & syntax\n2. Interfaces & Abstract Classes\n3. Multithreading basics', 'Build a multi-threaded chat server and client.' FROM skills WHERE name = 'Java'
UNION ALL SELECT id, 'The premier framework for rapidly building Java-based web apps and microservices.', '1. Dependency Injection (IoC)\n2. Spring MVC\n3. Spring Data JPA', 'Build a RESTful task management API with Spring Boot and MySQL.' FROM skills WHERE name = 'Spring Boot';
