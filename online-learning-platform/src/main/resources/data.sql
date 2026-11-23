
MERGE INTO course
    (id, title, description, instructor, category, difficulty, duration, created_at)
    KEY(id)
    VALUES
    (101, 'Introduction to Java',
    'Learn the basics of Java programming and object-oriented concepts.',
    'Sarah Johnson', 'Programming', 'Beginner', 20, CURRENT_TIMESTAMP),

    (102, 'Web Development Basics',
    'Learn HTML, CSS and the fundamentals of building websites.',
    'Michael Brown', 'Programming', 'Beginner', 15, CURRENT_TIMESTAMP),

    (103, 'UI and UX Design',
    'Explore user interface design and user experience principles.',
    'Emily Davis', 'Design', 'Intermediate', 25, CURRENT_TIMESTAMP),

    (104, 'Business Management',
    'Understand business planning, leadership and management.',
    'David Wilson', 'Business', 'Advanced', 30, CURRENT_TIMESTAMP),

    (105, 'Introduction to Cybersecurity',
    'Learn about online safety, security threats and data protection.',
    'Jessica Lee', 'Technology', 'Intermediate', 18, CURRENT_TIMESTAMP);
