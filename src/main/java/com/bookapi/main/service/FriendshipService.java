package com.bookapi.main.service;

import com.bookapi.main.dto.friendship.FriendshipCreateDto;
import com.bookapi.main.dto.friendship.FriendshipResponseDto;
import com.bookapi.main.dto.friendship.FriendResponseDto;
import com.bookapi.main.dto.user.PublicUserResponseDto;
import com.bookapi.main.entity.Friendship;
import com.bookapi.main.entity.User;
import com.bookapi.main.enums.FriendshipStatus;
import com.bookapi.main.mapper.FriendshipMapper;
import com.bookapi.main.repository.FriendshipRepository;
import com.bookapi.main.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/** Implements reader search and the friend-request lifecycle. */
@Service
public class FriendshipService {

    private final FriendshipRepository friendships;
    private final UserRepository users;
    private final FriendshipMapper mapper;

    public FriendshipService(FriendshipRepository friendships, UserRepository users, FriendshipMapper mapper) {
        this.friendships = friendships;
        this.users = users;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<PublicUserResponseDto> searchReaders(Long readerId, String query, int page, int size) {
        if (query == null || query.trim().length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must contain at least 2 characters");
        }
        Pageable pageable = PageRequests.create(page, size, "name", "asc", Set.of("name"));
        return users.findByNameContainingIgnoreCaseAndIdNot(query.trim(), readerId, pageable)
                .map(user -> new PublicUserResponseDto(user.getId(), user.getName()));
    }

    @Transactional
    public FriendshipResponseDto request(Long requesterId, FriendshipCreateDto request) {
        if (requesterId.equals(request.addresseeId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot send a friend request to yourself");
        }
        User requester = requireUser(requesterId);
        User addressee = requireUser(request.addresseeId());
        if (friendships.existsBetweenUsers(requesterId, addressee.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A friendship or request already exists");
        }
        try {
            return mapper.toResponseDto(friendships.saveAndFlush(Friendship.request(requester, addressee)));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A friendship or request already exists");
        }
    }

    @Transactional(readOnly = true)
    public List<FriendshipResponseDto> incoming(Long userId) {
        return friendships.findByAddressee_IdAndStatus(userId, FriendshipStatus.PENDING)
                .stream().map(mapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FriendshipResponseDto> outgoing(Long userId) {
        return friendships.findByRequester_IdAndStatus(userId, FriendshipStatus.PENDING)
                .stream().map(mapper::toResponseDto).toList();
    }

    @Transactional
    public FriendshipResponseDto respond(Long userId, Long friendshipId, FriendshipStatus response) {
        Friendship friendship = requireFriendship(friendshipId);
        if (!friendship.getAddressee().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend request not found");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Friend request is no longer pending");
        }
        friendship.respond(response);
        return mapper.toResponseDto(friendships.saveAndFlush(friendship));
    }

    @Transactional
    public void remove(Long userId, Long friendshipId) {
        Friendship friendship = requireFriendship(friendshipId);
        boolean requester = friendship.getRequester().getId().equals(userId);
        boolean addressee = friendship.getAddressee().getId().equals(userId);
        if (!requester && !addressee) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Friendship not found");
        }
        if (friendship.getStatus() == FriendshipStatus.PENDING && !requester) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend request not found");
        }
        friendships.delete(friendship);
    }

    @Transactional(readOnly = true)
    public List<FriendResponseDto> friends(Long userId) {
        return friendships.findByRequester_IdOrAddressee_Id(userId, userId).stream()
                .filter(friendship -> friendship.getStatus() == FriendshipStatus.ACCEPTED)
                .map(friendship -> {
                    User friend = friendship.getRequester().getId().equals(userId)
                            ? friendship.getAddressee()
                            : friendship.getRequester();
                    return new FriendResponseDto(friendship.getId(), friend.getId(), friend.getName());
                })
                .toList();
    }

    private User requireUser(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reader not found"));
    }

    private Friendship requireFriendship(Long friendshipId) {
        return friendships.findById(friendshipId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Friendship not found"));
    }
}
