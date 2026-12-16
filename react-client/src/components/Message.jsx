/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

// The green box for a success message, or the red box when type is "error". Nothing when there is no text.
function Message({ type = 'success', text }) {
  if (!text) {
    return null
  }
  return <p className={type === 'error' ? 'error-box' : 'message'}>{text}</p>
}

export default Message
