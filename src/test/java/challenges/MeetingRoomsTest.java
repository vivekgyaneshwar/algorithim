package challenges;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MeetingRoomsTest {

    @Test
    public void canAttendMeetingsWhenNoMeetingsOverlap() {
        MeetingRooms meetingRooms = new MeetingRooms();

        int[][] meetings = {{0, 30}, {31, 60}, {61, 120}};

        assertEquals(1, meetingRooms.minMeetingRooms(meetings));
    }

    @Test
    public void returnsMinimumRoomsWhenMeetingsOverlap() {
        MeetingRooms meetingRooms = new MeetingRooms();

        int[][] meetings = {{0, 30}, {15, 20}, {30, 60}};

        assertEquals(2, meetingRooms.minMeetingRooms(meetings));
    }
}
