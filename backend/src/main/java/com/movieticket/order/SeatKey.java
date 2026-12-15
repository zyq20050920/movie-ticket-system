package com.movieticket.order;

record SeatKey(int rowNo, int colNo) implements Comparable<SeatKey> {

    String label() {
        return rowNo + "排" + colNo + "列";
    }

    @Override
    public int compareTo(SeatKey other) {
        int rowCompare = Integer.compare(this.rowNo, other.rowNo);
        return rowCompare != 0 ? rowCompare : Integer.compare(this.colNo, other.colNo);
    }
}
