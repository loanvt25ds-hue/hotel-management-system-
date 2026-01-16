package model;

public class guests {

        private int guestId;
        private String fullName;
        private String phoneNumber;
        private String idCardNumber;

        public guests() {}

        public guests (int guestId, String fullName, String phoneNumber, String idCardNumber) {
            this.guestId = guestId;
            this.fullName = fullName;
            this.phoneNumber = phoneNumber;
            this.idCardNumber = idCardNumber;
        }

        // Getters and Setters
        public int getGuestId() { return guestId; }
        public void setGuestId(int guestId) { this.guestId = guestId; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

        public String getIdCardNumber() { return idCardNumber; }
        public void setIdCardNumber(String idCardNumber) { this.idCardNumber = idCardNumber; }
    }


