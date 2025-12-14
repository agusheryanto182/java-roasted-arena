package server.roasted_arena.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import server.roasted_arena.models.Creation;
import server.roasted_arena.models.Feedback;
import server.roasted_arena.models.FeedbackType;
import server.roasted_arena.repositories.CreationRepository;
import server.roasted_arena.repositories.FeedbackRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Data seeder for generating dummy data
 * Runs automatically on application startup
 * Only seeds if database is empty
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CreationRepository creationRepository;
    private final FeedbackRepository feedbackRepository;
    private final Random random = new Random();

    // Sample data arrays
    private static final String[] OWNER_NAMES = {
        "John Doe", "Jane Smith", "Bob Wilson", "Alice Johnson", "Charlie Brown",
        "Diana Prince", "Eve Martinez", "Frank Garcia", "Grace Lee", "Henry Chen"
    };

    private static final String[] CREATION_TITLES = {
        "Modern Website Design",
        "Mobile App UI/UX",
        "E-Commerce Platform",
        "Social Media Dashboard",
        "Portfolio Website",
        "Blog Template",
        "Landing Page Design",
        "Admin Panel Interface",
        "Restaurant Website",
        "Fitness App Mockup"
    };

    private static final String[] CREATION_DESCRIPTIONS = {
        "A clean and modern design with focus on user experience and accessibility.",
        "Innovative interface with smooth animations and intuitive navigation.",
        "Feature-rich platform with comprehensive functionality and beautiful aesthetics.",
        "Minimalist approach with emphasis on content and readability.",
        "Bold design with vibrant colors and engaging visual elements.",
        "Professional layout perfect for business and corporate use.",
        "Creative and unique design that stands out from the crowd.",
        "User-friendly interface with seamless interaction patterns.",
        "Responsive design that works flawlessly across all devices.",
        "Contemporary style with attention to detail and polish."
    };

    private static final String[] ROASTING_COMMENTS = {
        "The color scheme is quite outdated. Consider using more modern palettes.",
        "Navigation is confusing. Users might struggle to find what they need.",
        "Typography choices need improvement. Font sizes are inconsistent.",
        "Too much white space. The layout feels empty and unfinished.",
        "Performance is sluggish. Page load times need optimization.",
        "Mobile responsiveness is broken. Half the content is cut off.",
        "The design feels cluttered. Less is more in this case.",
        "Accessibility issues detected. Not all users can interact properly.",
        "Inconsistent design language. Some sections don't match the theme.",
        "The user flow is complicated. Simplification would help a lot."
    };

    private static final String[] TOSTING_COMMENTS = {
        "Absolutely stunning design! The attention to detail is remarkable.",
        "Love the color palette! It's modern and visually appealing.",
        "Navigation is intuitive and smooth. Great user experience!",
        "The typography is perfect. Very readable and professional.",
        "Excellent use of white space. The layout breathes beautifully.",
        "Performance is outstanding! Lightning fast load times.",
        "Mobile version looks amazing! Truly responsive design.",
        "Clean and minimalist. Exactly what modern design should be.",
        "Accessibility is top-notch. Everyone can use this easily.",
        "Cohesive design throughout. Every element works together perfectly."
    };

    private static final String[] FEEDBACK_AUTHORS = {
        "Design Critic", "UX Expert", "Frontend Dev", "Creative Director",
        "Product Manager", "UI Designer", "Happy User", "Industry Professional",
        "Tech Enthusiast", "Digital Artist", "Web Developer", "Brand Strategist"
    };

    private static final String[] COVER_IMAGES = {
        "https://images.unsplash.com/photo-1498050108023-c5249f4df085",
        "https://images.unsplash.com/photo-1460925895917-afdab827c52f",
        "https://images.unsplash.com/photo-1487058792275-0ad4aaf24ca7",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
        "https://images.unsplash.com/photo-1558655146-d09347e92766"
    };

    @Override
    public void run(String... args) {
        // Only seed if database is empty
        if (creationRepository.count() == 0) {
            log.info("Database is empty. Starting data seeding...");
            seedData();
            log.info("Data seeding completed successfully!");
        } else {
            log.info("Database already contains data. Skipping seeding.");
        }
    }

    /**
     * Main seeding method
     */
    private void seedData() {
        List<Creation> creations = new ArrayList<>();

        // Create 10 sample creations
        for (int i = 0; i < 10; i++) {
            Creation creation = createSampleCreation(i);
            creations.add(creation);
            
            // Add random feedbacks (3-8 per creation)
            int feedbackCount = random.nextInt(6) + 3;
            for (int j = 0; j < feedbackCount; j++) {
                createSampleFeedback(creation);
            }
        }

        log.info("Created {} creations with feedbacks", creations.size());
    }

    /**
     * Create a sample creation
     */
    private Creation createSampleCreation(int index) {
        Creation creation = new Creation();
        creation.setOwnerName(OWNER_NAMES[index % OWNER_NAMES.length]);
        creation.setTitle(CREATION_TITLES[index % CREATION_TITLES.length]);
        creation.setDescription(CREATION_DESCRIPTIONS[index % CREATION_DESCRIPTIONS.length]);
        
        // 70% chance of having a cover image
        if (random.nextDouble() < 0.7) {
            creation.setCover(COVER_IMAGES[random.nextInt(COVER_IMAGES.length)]);
        }
        
        // 50% chance of having a link
        if (random.nextDouble() < 0.5) {
            creation.setLink("https://example.com/project-" + (index + 1));
        }

        return creationRepository.save(creation);
    }

    /**
     * Create a sample feedback for a creation
     */
    private void createSampleFeedback(Creation creation) {
        Feedback feedback = new Feedback();
        feedback.setCreation(creation);
        
        // Random feedback type (60% roasting, 40% tosting)
        FeedbackType type = random.nextDouble() < 0.6 ? FeedbackType.ROASTING : FeedbackType.TOSTING;
        feedback.setType(type);
        
        // Feel level based on type
        if (type == FeedbackType.ROASTING) {
            // Roasting: levels 2-5 (more critical)
            feedback.setFeelLevel(random.nextInt(4) + 2);
            feedback.setContent(ROASTING_COMMENTS[random.nextInt(ROASTING_COMMENTS.length)]);
        } else {
            // Tosting: levels 3-5 (more positive)
            feedback.setFeelLevel(random.nextInt(3) + 3);
            feedback.setContent(TOSTING_COMMENTS[random.nextInt(TOSTING_COMMENTS.length)]);
        }
        
        feedback.setAuthorName(FEEDBACK_AUTHORS[random.nextInt(FEEDBACK_AUTHORS.length)]);
        
        // Generate random IP address
        feedback.setIpAddress(generateRandomIp());
        
        // Generate random token
        feedback.setClientToken(TokenUtil.generateClientToken());

        feedbackRepository.save(feedback);
    }

    /**
     * Generate random IP address
     */
    private String generateRandomIp() {
        return random.nextInt(256) + "." +
               random.nextInt(256) + "." +
               random.nextInt(256) + "." +
               random.nextInt(256);
    }
}

