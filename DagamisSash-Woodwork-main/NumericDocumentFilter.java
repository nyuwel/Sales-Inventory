import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

// This class is a reusable tool for text fields that should only accept numbers
class NumericDocumentFilter extends DocumentFilter {
    private final int maxLength;

    public NumericDocumentFilter(int maxLength) {
        this.maxLength = maxLength;
    }

    // This method is called when the user tries to paste text
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) 
            throws BadLocationException {
        if (isValid(fb.getDocument().getLength() + string.length(), string)) {
            super.insertString(fb, offset, string, attr);
        } else {
            // Optional: You could show a message here, 
            // but simply blocking the input is cleaner for real-time validation.
            // System.out.println("Invalid character blocked: " + string); 
        }
    }

    // This method is called when the user tries to type a character
    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) 
            throws BadLocationException {
        if (text == null) {
            super.replace(fb, offset, length, text, attrs);
            return;
        }
        
        // Check for max length and if all characters are digits
        if (isValid(fb.getDocument().getLength() - length + text.length(), text)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }
    
    // Core validation logic
    private boolean isValid(int totalLength, String text) {
        // 1. Check Max Length
        if (maxLength > 0 && totalLength > maxLength) {
            return false;
        }

        // 2. Check for Non-Digit Characters
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                // Return false if a non-digit character is found
                return false;
            }
        }
        return true;
    }
}